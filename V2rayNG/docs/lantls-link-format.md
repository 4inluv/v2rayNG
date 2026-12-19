# lantls share link format

`lantls` is a private, single-user outbound protocol implemented in the
companion Xray-core fork (`proxy/lantls`). The core has supported it since the
`lantls-outbound` branch; this document describes the app-layer share link
format used by v2rayNG to import, store, share and connect lantls profiles
(subscription / clipboard / QR), on par with the other protocols.

## Format

```
lantls://<key>@<server>:<port>?deployment=<id>&device=<n>&secret=<masterSecret>&sni=<serverName>&fp=<fingerprint>#<remarks>
```

Example (placeholder values):

```
lantls://MC4CAQAwBQYDK2VwBCIEIAAA…@sg.example.com:443?deployment=sg&device=1&secret=AAA…%3D&sni=sg.example.com&fp=chrome#lantls-sg
```

All components follow the app's usual conventions: the user-info and every
query value are `encodeURIComponent`-encoded, and the fragment is the
URL-encoded remarks string.

### Components

| Component    | Meaning                                                                 |
| ------------ | ----------------------------------------------------------------------- |
| `<key>`      | Device private key, PEM armor stripped: only the base64 body of the `-----BEGIN PRIVATE KEY-----` block, whitespace removed. Parsing rebuilds the PEM with a 64-column wrap. |
| `<server>`   | Server address (domain or IP).                                          |
| `<port>`     | Server port. Defaults to the app default port when omitted.             |
| `deployment` | **Required.** Deployment id (`deploymentId` in the core config).        |
| `device`     | Numeric device id (`deviceId`). Defaults to `1`.                        |
| `secret`     | **Required.** Deployment master secret, base64 (`masterSecret`).        |
| `sni`        | TLS server name (`serverName`). Defaults to `<server>` when absent.    |
| `fp`         | TLS fingerprint for the core (`fingerprint`): `chrome` (default) or `go`. |
| `#<remarks>` | Display name.                                                           |

A link missing the key, `deployment`, or `secret` is invalid and is skipped
during import, like other protocols' malformed links.

## Profile storage

The extra fields live on `ProfileItem` as `lantlsDeploymentId`,
`lantlsDeviceId`, `lantlsDevicePrivateKey` (full PEM) and `lantlsMasterSecret`.
The server name reuses the existing `sni` field and the fingerprint reuses
`fingerPrint`, mirroring how the core config names them (`serverName`,
`fingerprint`).

## Generated core outbound

Selecting a lantls profile produces exactly this outbound settings shape
(no stream settings, mux always disabled):

```json
{
  "protocol": "lantls",
  "settings": {
    "address": "<server>",
    "port": 443,
    "serverName": "<sni>",
    "deploymentId": "<deployment>",
    "deviceId": 1,
    "devicePrivateKey": "-----BEGIN PRIVATE KEY-----\n…\n-----END PRIVATE KEY-----",
    "masterSecret": "<base64>",
    "fingerprint": "chrome"
  }
}
```

## Limitations

- The `v2rayn://` interop format has no lantls mapping; exporting a lantls
  profile through it is not supported (use the `lantls://` link instead).
- The core must be built from the lantls-capable fork (via the
  AndroidLibXrayLite AAR); a stock Xray-core rejects the `lantls` protocol.
