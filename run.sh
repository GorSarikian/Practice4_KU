#!/usr/bin/env bash
set -euo pipefail

# When piped from git show, use the current checkout.
if [[ -n ${BASH_SOURCE[0]:-} ]]; then
    cd -- "$(dirname -- "${BASH_SOURCE[0]}")"
fi

usage() {
    echo 'Usage: ./run.sh build | test | demo 1..5 | asm input.asm output.bin [--test] | vm input.bin dump.xml first last' >&2
    exit 1
}

case "${1:-}" in
    demo) [[ $# -eq 2 && $2 == [1-5] ]] || usage ;;
    build|test) [[ $# -eq 1 ]] || usage ;;
    asm) [[ $# -eq 3 || ( $# -eq 4 && $4 == --test ) ]] || usage ;;
    vm) [[ $# -eq 5 ]] || usage ;;
    *) usage ;;
esac

if [[ $1 == demo ]]; then
    stage=$2
    stage_dir=$(mktemp -d "${TMPDIR:-/tmp}/practice4-stage${stage}.XXXXXX")
    trap 'rm -rf -- "$stage_dir"' EXIT
    git archive "stage$stage" | tar -xf - -C "$stage_dir"
    cp run.sh "$stage_dir/run.sh"
    cd -- "$stage_dir"

    run_example() {
        local example=$1 first=$2 last=$3
        echo "=== $example.asm ==="
        ./run.sh asm "examples/$example.asm" "build/$example.bin"
        ./run.sh vm "build/$example.bin" "build/$example.xml" "$first" "$last"
        cat "build/$example.xml"
    }

    case "$stage" in
        1|2) ./run.sh asm examples/spec.asm build/spec.bin --test ;;
        3) run_example copy 10 22 ;;
        4) run_example sqrt 30 32 ;;
        5)
            run_example vector1 100 105
            run_example vector2 100 105
            run_example vector3 100 105
            ;;
    esac
    exit 0
fi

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
