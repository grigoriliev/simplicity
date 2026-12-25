#!/bin/sh
# Run from the repository root after mvn package.
set -eu
lib=$(realpath "$1")
shift
test "$#" -gt 0
cd "$(dirname "$0")"
work=$(mktemp -d)
trap 'rm -rf "$work"' EXIT

for compiler do
	out=$(mktemp -d "$work/build.XXXXXX")
	path=$lib
	for name in alpha beta driver; do
		src=$out/$name
		classes=$src/classes
		mkdir -p "$classes"
		if [ "$name" = driver ]; then
			echo 'module driver { requires alpha; requires beta; }' > "$src/module-info.java"
			cp Both.java "$src/"
		else
			echo "module $name { requires eu.ideya.simplicity; exports $name; }" > "$src/module-info.java"
			sed "s/owner/$name/g" Text.java > "$src/Text.java"
			res=$classes/$name/internal
			mkdir -p "$res"
			printf 'key=%s-root\namount=Total {0,number}\n' "$name" > "$res/Labels.properties"
			echo "key=$name-de" > "$res/Labels_de.properties"
			echo "key=$name-fr" > "$res/Fallback_fr.properties"
		fi
		"$compiler/bin/javac" --release 11 -p "$path" -d "$classes" "$src"/*.java
		"$compiler/bin/jar" cf "$out/$name.jar" -C "$classes" .
		"$compiler/bin/jar" --describe-module --file "$out/$name.jar"
		path=$path:$out/$name.jar
	done

	for runtime do
		echo "Compiler $compiler, runtime $runtime"
		for mode in default direct target reference lambda module; do
			"$runtime/bin/java" -cp "$path" alpha.Text "$mode"
			"$runtime/bin/java" -p "$path" -m alpha/alpha.Text "$mode"
		done
		"$runtime/bin/java" -cp "$path" driver.Both
		"$runtime/bin/java" -p "$path" -m driver/driver.Both
	done
done
