#!/bin/sh
set -eu

usage() { echo "usage: scripts/rename.sh <package, e.g. com.acme.notes> <app name> [two letters]" >&2; exit 2; }
[ $# -ge 2 ] || usage
package="$1"
name="$2"
letters="${3:-$(printf '%s' "$name" | tr -cd '[:alnum:]' | cut -c1-2)}"
echo "$package" | grep -Eq '^[a-z][a-z0-9_]*(\.[a-z][a-z0-9_]*)+$' || { echo "invalid package: $package" >&2; exit 2; }
case "$name" in *'|'*|*'\'*) echo "the name cannot contain | or \\" >&2; exit 2 ;; esac
[ ${#letters} -ge 1 ] && [ ${#letters} -le 2 ] || { echo "letters must be one or two characters" >&2; exit 2; }

root="$(cd "$(dirname "$0")/.." && pwd)"
cd "$root"
old="com.example.app"
case "$package" in "$old" | "$old".*) echo "choose a package outside $old" >&2; exit 2 ;; esac
grep -q "^app.id=$old$" product.properties || { echo "already renamed: app.id is not $old" >&2; exit 1; }
old_path="com/example/app"
new_path="$(echo "$package" | tr . /)"

for base in app/src/*/kotlin app/src/*/sqldelight androidApp/src/main/kotlin; do
  [ -d "$base/$old_path" ] || continue
  mkdir -p "$base/$new_path"
  for entry in "$base/$old_path"/* "$base/$old_path"/.[!.]*; do
    [ -e "$entry" ] && mv "$entry" "$base/$new_path/"
  done
  rmdir -p "$base/$old_path" 2>/dev/null || true
done

grep -rlF --exclude-dir=build "$old" app androidApp e2e --include='*.kt' --include='*.kts' --include='*.sq' --include='*.yaml' --include='*.xml' |
  while IFS= read -r file; do
    sed "s/$(echo "$old" | sed 's/\./\\./g')/$package/g" "$file" > "$file.tmp" && mv "$file.tmp" "$file"
  done

prefix="${package%.*}"
sed -e "s|^app.id=.*|app.id=$package|" -e "s|^app.name=.*|app.name=$name|" -e "s|^brand.letters=.*|brand.letters=$letters|" \
  product.properties > product.properties.tmp && mv product.properties.tmp product.properties
sed "s|bundleIdPrefix: .*|bundleIdPrefix: $prefix|" iosApp/project.yml > iosApp/project.yml.tmp && mv iosApp/project.yml.tmp iosApp/project.yml
scripts/ios-config.sh

echo "Renamed to $name ($package). Next: set brand.color in product.properties and run ./gradlew brand"
