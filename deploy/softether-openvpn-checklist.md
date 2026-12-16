# SoftEther deployment checklist

- Use SoftEther VPN **Stable Edition** for production unless you deliberately accept Developer Edition's experimental status.
- Configure a Virtual Hub named `MEDO` (or update `VPN_HUB`).
- Enable the OpenVPN clone server and export its client configuration.
- Configure a valid server certificate and trusted CA; never disable TLS verification.
- Create a SoftEther VPN user matching each app account's `vpn_username` and `vpn_password` in `vpn_credentials`.
- Set up SecureNAT or a properly routed/bridged network and verify DNS, IPv4, IPv6 leak behaviour, and firewall rules.
- Configure `VPN_PUBLIC_HOST`, `VPN_OPENVPN_PORT`, and `VPN_PROFILE_CA_PEM` in the API environment.
- Confirm the API-generated profile matches the exact exported SoftEther OpenVPN profile. SoftEther builds can differ in certificate directives and cipher defaults; use the exported file as the authoritative template before public launch.
- Restrict SoftEther management and JSON-RPC to a private interface; do not expose management credentials to Android clients.
