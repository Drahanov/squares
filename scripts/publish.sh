#!/bin/zsh
# Uploads the library to Maven Central: ./scripts/publish.sh (macOS only).
#
# The version comes from VERSION_NAME in gradle.properties. Nothing becomes public until you press Publish at
# https://central.sonatype.com/publishing/deployments
#
# Needs the Central token in ~/.gradle/gradle.properties (mavenCentralUsername, mavenCentralPassword) and the
# signing key in gpg. The passphrase is typed into a macOS window and is never printed or saved.

KEY=63D297FEBF765A8EA17D34895F53BCD75FE47BF5 # public key ID, not a secret

cd "${0:A:h}/.." || exit 1
version=$(sed -n 's/^VERSION_NAME=//p' gradle.properties)

pass="$(osascript -e "display dialog \"Passphrase for your signing key.\n\nThis uploads version $version to Sonatype.\" with title \"Publish squares $version\" default answer \"\" with hidden answer buttons {\"Cancel\", \"Upload\"} default button \"Upload\" cancel button \"Cancel\"" -e 'text returned of result' 2>/dev/null)"
[[ -n "$pass" ]] || { echo "Cancelled, nothing uploaded."; exit 1; }

key="$(print -r -- "$pass" | gpg --batch --pinentry-mode loopback --passphrase-fd 0 --armor --export-secret-keys $KEY)"
[[ -n "$key" ]] || { echo "Could not unlock the key, nothing uploaded."; exit 2; }

echo "Uploading $version..."
ORG_GRADLE_PROJECT_signingInMemoryKey="$key" ORG_GRADLE_PROJECT_signingInMemoryKeyPassword="$pass" \
  ./gradlew publishToMavenCentral --no-configuration-cache --console=plain
