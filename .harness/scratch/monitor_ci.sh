#!/bin/bash
for i in $(seq 1 10); do
  echo "=== CHECK $i: $(date '+%H:%M:%S') ==="
  result=$(curl -s -H "Accept: application/vnd.github+json" -H "Authorization: Bearer ghp_redacted" "https://api.github.com/repos/nonlychin/ReGlow/actions/runs/51715489178" 2>/dev/null | python3 -c "import sys,json; d=json.load(sys.stdin); print(d.get('status','?'), d.get('conclusion','?'))" 2>/dev/null || echo "ERROR")
  echo "Status: $result"
  echo "$result" | grep -q "completed" && break
  sleep 20
done
