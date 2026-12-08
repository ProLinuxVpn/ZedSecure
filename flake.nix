{
  description = "ProLinux — VPN client";

  inputs = {
    nixpkgs.url = "github:NixOS/nixpkgs/nixos-unstable";
    flake-utils.url = "github:numtide/flake-utils";
  };

  outputs = { self, nixpkgs, flake-utils }:
    flake-utils.lib.eachSystem [ "x86_64-linux" "aarch64-linux" ] (system:
      let
        pkgs = nixpkgs.legacyPackages.${system};
        version = "3.2.0";
        tarball = {
          x86_64-linux = { arch = "x86_64"; hash = "sha256-iHuEAmC1IBPSaN9IsDtGTJiXod9NgbZM80Lncvj9dEY="; };
          aarch64-linux = { arch = "aarch64"; hash = "sha256-lIa/ZyRpnFV8rlekna7QjIjsPm/SuAM3369OU3Q8K50="; };
        }.${system};

        prolinux = pkgs.stdenv.mkDerivation {
          pname = "prolinux";
          inherit version;

          src = pkgs.fetchurl {
            url = "https://github.com/ProLinuxVpn/ZedSecure/releases/download/v${version}/ProLinux-${version}-linux-${tarball.arch}.tar.gz";
            inherit (tarball) hash;
          };

          nativeBuildInputs = with pkgs; [ autoPatchelfHook makeWrapper copyDesktopItems ];

          buildInputs = with pkgs; [
            alsa-lib at-spi2-atk cairo cups.lib dbus.lib expat fontconfig
            freetype gdk-pixbuf glib gtk3 libGL libxkbcommon nss nspr pango
            stdenv.cc.cc.lib xorg.libX11 xorg.libXext xorg.libXi xorg.libXrender
            xorg.libXtst zlib
          ];

          desktopItems = [
            (pkgs.makeDesktopItem {
              name = "prolinux";
              exec = "prolinux";
              icon = "prolinux";
              desktopName = "ProLinux";
              startupWMClass = "prolinux-ProLinux";
              categories = [ "Network" ];
            })
          ];

          installPhase = ''
            runHook preInstall
            mkdir -p $out/share/prolinux $out/bin
            cp -r ./* $out/share/prolinux/

            bin=$(find $out/share/prolinux/bin -maxdepth 1 -type f -perm -u+x | head -1)
            makeWrapper "$bin" $out/bin/prolinux \
              --prefix LD_LIBRARY_PATH : ${pkgs.lib.makeLibraryPath [ pkgs.systemdLibs ]}

            icon=$(find $out/share/prolinux -name '*.png' | head -1)
            if [ -n "$icon" ]; then
              install -Dm444 "$icon" $out/share/icons/hicolor/512x512/apps/prolinux.png
            fi
            runHook postInstall
          '';

          meta = with pkgs.lib; {
            description = "VPN client with Xray, sing-box, Psiphon, Tor and DNS tunnels";
            homepage = "https://github.com/ProLinuxVpn/ZedSecure";
            license = licenses.agpl3Plus;
            platforms = [ "x86_64-linux" "aarch64-linux" ];
            mainProgram = "prolinux";
          };
        };
      in
      {
        packages.default = prolinux;
        packages.prolinux = prolinux;

        apps.default = flake-utils.lib.mkApp { drv = prolinux; };
      });
}
