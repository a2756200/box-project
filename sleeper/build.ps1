# Build script (sanitized). Secrets are NOT hardcoded — provide via environment.
# Prereqs: Android build-tools, an android.jar, a JDK, and your OWN keystore.
#
# Before first run, create a keystore (do NOT commit it):
#   keytool -genkeypair -keystore debug.keystore -alias mykey \
#           -keyalg RSA -keysize 2048 -validity 10000
# Then set env vars:
#   $env:KS_PASS = "your-keystore-password"
#   $env:KS_ALIAS = "mykey"
#
$ErrorActionPreference = "Stop"
$root = $PSScriptRoot
$BT   = "F:\android-sdk\build-tools\34.0.0"          # <-- adjust to your SDK
$AJ   = "F:\android-sdk\platforms\android-34\android.jar"
$JT   = "C:\Program Files\Microsoft\jdk-17.0.21.103-hotspot\bin"  # <-- adjust
$KS   = Join-Path $root "debug.keystore"             # local, git-ignored
$ALIAS= $env:KS_ALIAS
$PASS = $env:KS_PASS
if(-not $ALIAS -or -not $PASS){ throw "Set env KS_ALIAS and KS_PASS first (do not hardcode)." }
Set-Location $root

Remove-Item compiled.zip,base.apk,classes.dex,aligned.apk,app.apk -ErrorAction SilentlyContinue
Remove-Item -Recurse classes,dexout,gen -ErrorAction SilentlyContinue
New-Item -ItemType Directory -Force -Path classes,dexout,gen | Out-Null

& "$BT\aapt2.exe" compile --dir res -o compiled.zip
& "$BT\aapt2.exe" link -o base.apk -I $AJ --manifest AndroidManifest.xml --java gen compiled.zip
& "$JT\javac.exe" -encoding UTF-8 -source 8 -target 8 -bootclasspath $AJ -classpath gen -d classes (Get-ChildItem -Recurse gen\*.java).FullName (Get-ChildItem -Recurse java\*.java).FullName
$cls = (Get-ChildItem -Recurse classes\*.class).FullName
& "$JT\java.exe" -cp "$BT\lib\d8.jar" com.android.tools.r8.D8 --min-api 21 --release --lib $AJ --output dexout $cls
Copy-Item dexout\classes.dex classes.dex
& "$BT\aapt.exe" add base.apk classes.dex | Out-Null
& "$BT\zipalign.exe" -f 4 base.apk aligned.apk
& "$JT\java.exe" -cp "$BT\lib\apksigner.jar" com.android.apksigner.ApkSignerTool sign --ks $KS --ks-key-alias $ALIAS --ks-pass pass:$PASS --key-pass pass:$PASS --out app.apk aligned.apk
Write-Host ("DONE size=" + (Get-Item app.apk).Length)
