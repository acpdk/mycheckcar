#!/bin/sh
set -eu

root="$(cd "$(dirname "$0")/.." && pwd)"
value() { grep "^$1=" "$root/product.properties" | cut -d= -f2-; }

mkdir -p "$root/iosApp/Configuration"
cat > "$root/iosApp/Configuration/Product.xcconfig" <<CONFIG
PRODUCT_BUNDLE_IDENTIFIER = $(value app.id)
APP_NAME = $(value app.name)
MARKETING_VERSION = $(value app.version.name)
CURRENT_PROJECT_VERSION = $(value app.version.code)
APP_LINKS_HOST = $(value app.links.host)
BACKEND_ORIGIN = $(value backend.origin | sed 's#//#/$()/#')
WEB_BILLING_STOREFRONTS = $(value ios.web.billing.storefronts)
DEVELOPMENT_TEAM = $(value ios.team.id)
CONFIG
