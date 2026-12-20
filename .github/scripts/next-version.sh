#!/usr/bin/env bash
set -euo pipefail

# Prints the newest vX.Y.Z tag, or exits with an error when the repo has none.
latest_tag() {
  local tag
  tag=$(git tag --list 'v[0-9]*' --sort=-v:refname | head -n 1)
  if [ -z "$tag" ]; then
    echo "No vX.Y.Z tag found. Seed one first: git tag -a v1.0.0 origin/main -m v1.0.0 && git push origin v1.0.0" >&2
    exit 1
  fi
  echo "$tag"
}

# Prints major, minor, patch or none: the biggest bump implied by the non-merge commits in a revision range.
bump_level() {
  local range="$1"
  local subjects bodies
  subjects=$(git log "$range" --no-merges --format=%s)
  bodies=$(git log "$range" --no-merges --format=%b)

  if [ -z "$subjects" ]; then
    echo none
  elif grep -Eq '^[A-Za-z]+(\([^)]*\))?!:' <<< "$subjects" || grep -Eq '^BREAKING[ -]CHANGE:' <<< "$bodies"; then
    echo major
  elif grep -Eiq '^feat(\([^)]*\))?:' <<< "$subjects"; then
    echo minor
  else
    echo patch
  fi
}

# Prints the tag's version with the given bump applied, e.g. v1.2.3 + minor -> v1.3.0.
apply_bump() {
  local tag="$1"
  local level="$2"
  local major minor patch
  IFS=. read -r major minor patch <<< "${tag#v}"

  case "$level" in
    major)
      major=$((major + 1))
      minor=0
      patch=0
      ;;
    minor)
      minor=$((minor + 1))
      patch=0
      ;;
    patch)
      patch=$((patch + 1))
      ;;
  esac
  echo "v${major}.${minor}.${patch}"
}

# Prints the next version for the commits between the newest tag and the given ref. Usage: next-version.sh <head-ref>
main() {
  if [ "$#" -ne 1 ]; then
    echo "Usage: next-version.sh <head-ref>" >&2
    exit 2
  fi
  local head_ref="$1"
  local tag level
  tag=$(latest_tag)
  level=$(bump_level "$tag..$head_ref")
  apply_bump "$tag" "$level"
}

main "$@"
