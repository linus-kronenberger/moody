// Allow accessing the dev server from mobile devices on the same local network
if (config.devServer) {
    config.devServer.host = "0.0.0.0";
    config.devServer.allowedHosts = "all";
}
