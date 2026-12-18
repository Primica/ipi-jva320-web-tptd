{
  description = "Environnement de développement jva320 (Spring Boot / Maven / Podman)";

  inputs = {
    nixpkgs.url = "github:NixOS/nixpkgs/nixos-unstable";
  };

  outputs =
    { self, nixpkgs }:
    let
      systems = [
        "x86_64-linux"
        "aarch64-linux"
        "x86_64-darwin"
        "aarch64-darwin"
      ];
      forAllSystems = nixpkgs.lib.genAttrs systems;
    in
    {
      devShells = forAllSystems (
        system:
        let
          pkgs = nixpkgs.legacyPackages.${system};
        in
        {
          default = pkgs.mkShell {
            packages = with pkgs; [
              jdk17
              maven
              gnumake
              podman
              podman-compose
              postgresql
              procps # pkill pour make stop
            ];

            JAVA_HOME = "${pkgs.jdk17.home}";

            shellHook = ''
              _root="$(git rev-parse --show-toplevel 2>/dev/null || pwd)"
              export JVA320_ROOT="$_root"

              # Podman 100 % local au projet (pas de service / config NixOS)
              mkdir -p \
                "$JVA320_ROOT/.podman/storage" \
                "$JVA320_ROOT/.podman/run" \
                "$JVA320_ROOT/.podman/xdg/containers"

              # policy + registries lus via XDG (requis sans /etc/containers)
              ln -sfn "$JVA320_ROOT/.containers/policy.json" \
                "$JVA320_ROOT/.podman/xdg/containers/policy.json"
              ln -sfn "$JVA320_ROOT/.containers/registries.conf" \
                "$JVA320_ROOT/.podman/xdg/containers/registries.conf"

              printf '%s\n' \
                '[storage]' \
                'driver = "overlay"' \
                "graphroot = \"$JVA320_ROOT/.podman/storage\"" \
                "runroot = \"$JVA320_ROOT/.podman/run\"" \
                > "$JVA320_ROOT/.podman/xdg/containers/storage.conf"

              printf '%s\n' \
                '[engine]' \
                'cgroup_manager = "cgroupfs"' \
                'events_logger = "file"' \
                > "$JVA320_ROOT/.podman/xdg/containers/containers.conf"

              export XDG_CONFIG_HOME="$JVA320_ROOT/.podman/xdg"
              export CONTAINERS_STORAGE_CONF="$JVA320_ROOT/.podman/xdg/containers/storage.conf"
              export CONTAINERS_CONF="$JVA320_ROOT/.podman/xdg/containers/containers.conf"
              export CONTAINERS_REGISTRIES_CONF="$JVA320_ROOT/.containers/registries.conf"

              echo "jva320: JDK 17 + Maven + Podman (local .podman/)"
            '';
          };
        }
      );
    };
}
