#!/usr/bin/env bash
set -eu

exec 3<>"/dev/tcp/127.0.0.1/$APP_PORT"
printf 'GET %s HTTP/1.1\r\nHost: localhost\r\nConnection: close\r\n\r\n' "$1" >&3
read -r protocol status _ <&3
[[ $protocol == HTTP/* && $status == 200 ]]
