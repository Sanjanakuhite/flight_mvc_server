#!/usr/bin/env bash
set -e

if [ -z "$RAPIDAPI_KEY" ]; then
  echo "RAPIDAPI_KEY is missing"
  exit 1
fi

mvn spring-boot:run
