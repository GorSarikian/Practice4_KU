#!/usr/bin/env bash
set -euo pipefail

# When piped from git show, use the current checkout.
if [[ -n ${BASH_SOURCE[0]:-} ]]; then
    cd -- "$(dirname -- "${BASH_SOURCE[0]}")"
fi

usage() {
    echo 'Usage: ./run.sh build | test | asm input.asm output.bin [--test] | vm input.bin dump.xml first last' >&2
    exit 1
}

case "${1:-}" in
    build|test) [[ $# -eq 1 ]] || usage ;;
    asm) [[ $# -eq 3 || ( $# -eq 4 && $4 == --test ) ]] || usage ;;
    vm) [[ $# -eq 5 ]] || usage ;;
    *) usage ;;
esac

if [[ $1 == vm && ! -f src/Interpreter.java ]]; then
    echo 'The interpreter is available starting with stage3.' >&2
    exit 1
fi

java=java
javac=javac
if [[ -n ${JAVA_HOME:-} && -x "$JAVA_HOME/bin/javac" && -x "$JAVA_HOME/bin/java" ]]; then
    java="$JAVA_HOME/bin/java"
    javac="$JAVA_HOME/bin/javac"
elif [[ $(uname -s) == Darwin ]]; then
    if jdk=$(/usr/libexec/java_home -v '17+' 2>/dev/null); then
        java="$jdk/bin/java"
        javac="$jdk/bin/javac"
    fi
fi

if ! "$javac" -version >/dev/null 2>&1; then
    echo 'Install JDK 17 or newer and set JAVA_HOME or add its bin directory to PATH.' >&2
    exit 1
fi

mkdir -p build
"$javac" --release 17 -encoding UTF-8 -d build src/*.java tests/*.java

case "$1" in
    test) exec "$java" -cp build Tests ;;
    asm) shift; exec "$java" -cp build Assembler "$@" ;;
    vm) shift; exec "$java" -cp build Interpreter "$@" ;;
esac
