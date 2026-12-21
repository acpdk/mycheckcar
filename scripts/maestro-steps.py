"""Prints each Maestro step and its status, so a red e2e run says where it stopped in the log."""
import json
import sys

for path in sys.argv[1:]:
    print(f"== {path}")
    with open(path) as f:
        for step in json.load(f):
            command = step.get("command", {})
            name = next(iter(command), "?")
            status = step.get("metadata", {}).get("status", "?")
            error = step.get("metadata", {}).get("error", {}) or {}
            print(f"{status:10} {name} {json.dumps(command.get(name, {}))[:160]} {error.get('message', '')}")
