{
  pkgs ? import (builtins.fetchGit {
    url = "https://github.com/NixOS/nixpkgs.git";
    shallow = true;
    ref = "refs/tags/25.11";
  }) {
    config.allowUnfree = true;
    config.android_sdk.accept_license = true;
  }
}: let
  androidComposition = pkgs.androidenv.composeAndroidPackages {
    platformVersions = [ "36" ];
    systemImageTypes = [ "google_apis_playstore" ];
    abiVersions = [ "amr64-v8a" ];
    buildToolsVersions = [ "35.0.0" ];
  };
  java = pkgs.javaPackages.compiler.temurin-bin.jdk-21;
  android-sdk = androidComposition.androidsdk;
in pkgs.mkShell {
  buildInpunts = with pkgs; [
    codeql
    java
    android-sdk
  ];

  shellHook = ''
    export ANDROID_HOME="${android-sdk}"
    export JAVA_HOME="${java}"
    export PATH="${android-sdk}/bin:${java}/bin:${pkgs.codeql}/bin:$PATH"
  '';
}

