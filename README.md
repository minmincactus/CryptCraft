# CraftCrypt: Encrypted Messaging for Minecraft

## Overview

CraftCrypt is a Minecraft Paper server plugin that adds encrypted messaging between players. Instead of sending messages in plain text, messages are encrypted using a hybrid cryptographic system combining RSA and AES-GCM.

The goal of this project is to explore how encryption works in real networked systems, while also analyzing what privacy is *not* protected (like metadata).


## Features

- Per-player public/private key generation (`/keygen`)
- Encrypted messaging between players (`/encmsg`)
- Inbox system for stored encrypted messages (`/inbox`)
- Clickable message decryption (no need to type IDs)
- AES-GCM integrity protection (detects tampering)
- Server-side metadata logging for analysis


## How It Works

CraftCrypt uses hybrid encryption, similar to real-world systems like HTTPS. This design uses a server-side plugin to handle message storage and delivery while still ensuring that message contents remain encrypted.

### Encryption Flow
1. Sender types message
2. Generate AES session key
3. Encrypt message with AES-GCM
4. Encrypt AES key with recipient's RSA public key
5. Store encrypted package on server


### Decryption Flow
1. Recipient opens inbox
2. Clicks message
3. RSA decrypts AES key
4. AES decrypts message
5. Original message displayed


## Commands

| Command | Description |
|--------|------------|
| `/keygen` | Generate your key pair |
| `/pubkey` | View your public key |
| `/encmsg <player> <message>` | Send encrypted message |
| `/inbox` | View encrypted messages |
| `/decmsg <id>` | Decrypt message |

Inbox messages are clickable, so you usually won’t need `/decmsg`.



## Setup

### Requirements

- Java 21
- Minecraft Java Edition
- Paper server (1.21+)



### Run Server

```bash
java -jar paper.jar
```

Accept EULA:
```bash
nano eula.txt
```

Change:
```bash
eula=true
```

### Build Plugin
```bash
./gradlew build
```

### Install Plugin
```bash
cp build/libs/craftcrypt-1.0-SNAPSHOT.jar ~/mc-server/plugins/
```

Restart server.


### Join Minecraft Server
1. Click Multiplayer
2. Enter *localhost* as the server address

### Testing

Run:
```bash
./gradlew test
```

#### Tests include:
- encryption/decryption
- tampering detection



## Security Analysis

### Confidentiality

Messages are encrypted using AES-GCM, ensuring that only the intended recipient can read the message content.

### Integrity

AES-GCM provides built-in authentication. If any part of the ciphertext is modified, decryption will fail.

### Hybrid Encryption

The system uses:
- RSA → to encrypt the AES session key  
- AES → to encrypt the actual message  

This is more efficient and mirrors real-world systems like HTTPS.

### Metadata Leakage

Even though message content is encrypted, the server can still observe:

- sender  
- recipient  
- timestamps  
- frequency of communication  

This demonstrates that encryption alone does not guarantee full privacy.

### Trust Model

Because this is a server-side plugin:

- private keys are stored on the server  
- the server could potentially access or modify data  

This means the system is **not fully end-to-end encrypted** and requires trust in the server.

### Limitations

- No public key verification (vulnerable to impersonation)  
- No forward secrecy  
- Metadata is not protected  
