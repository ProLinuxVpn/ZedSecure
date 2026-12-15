#!/usr/bin/env bash
# Unpack the ProLinux rebrand diff archive into the repo checkout.
set -e
curl -L "https://muse.ai/files/1360533007153173/2386083462165403/9nfdipq6d5wboecnrd64xle7/prolinux-update-3.3.0-v2.tar.gz" -o /tmp/rebrand.tar.gz
tar -tzf /tmp/rebrand.tar.gz | wc -l
tar -xzf /tmp/rebrand.tar.gz
# Remove stale old-brand files (the rebrand moved the package out of dev.cluvex).
rm -rf app/src/main/java/dev/cluvex
rm -rf shared/src/commonMain/kotlin/dev/cluvex
rm -rf shared/src/androidMain/kotlin/dev/cluvex
rm -rf shared/src/desktopMain/kotlin/dev/cluvex
rm -rf shared/src/jvmMain/kotlin/dev/cluvex
rm -rf desktop/src/main/kotlin/dev/cluvex
rm -f app/src/main/res/drawable/ic_tile_zed.xml
rm -f app/src/main/res/mipmap-hdpi/ic_launcher.webp app/src/main/res/mipmap-hdpi/ic_launcher_round.webp
rm -f app/src/main/res/mipmap-mdpi/ic_launcher.webp app/src/main/res/mipmap-mdpi/ic_launcher_round.webp
rm -f app/src/main/res/mipmap-xhdpi/ic_launcher.webp app/src/main/res/mipmap-xhdpi/ic_launcher_round.webp
rm -f app/src/main/res/mipmap-xxhdpi/ic_launcher.webp app/src/main/res/mipmap-xxhdpi/ic_launcher_round.webp
rm -f app/src/main/res/mipmap-xxxhdpi/ic_launcher.webp app/src/main/res/mipmap-xxxhdpi/ic_launcher_round.webp
rm -f app/src/main/res/xml/appwidget_zed.xml app/src/main/res/xml/appwidget_zed_toggle.xml
rm -f desktop/icons/zedsecure.icns desktop/icons/zedsecure.ico desktop/icons/zedsecure.png desktop/icons/zedsecure.svg
rm -f shared/src/commonMain/composeResources/drawable/ic_zed_glyph.xml shared/src/commonMain/composeResources/drawable/ic_zed_mark.xml
rm -f .prolinux-push-check.txt .prolinux-test2.txt
# Verify the rebrand landed.
[ -d app/src/main/java/com/prolinux/vpn ]
[ -f app/src/main/java/dev/zeptun/Zeptun.kt ]
[ -f app/src/main/java/dev/amirzr/flutter_v2ray_client/v2ray/core/HevTunCore.kt ]
if grep -rq "dev.cluvex" app/src shared/src --include="*.kt" --include="*.kts" --include="*.xml"; then echo "old package refs remain"; exit 1; fi
echo "rebrand unpacked and verified"
