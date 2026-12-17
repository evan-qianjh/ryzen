
#!/usr/bin/env bash

#
# AES encryption/decryption utility
#
# Compatible with:
# com.qianjh.ryzen.framework.security.util.AESUtils
#
# Algorithm: AES/CBC/PKCS5Padding
# Key: UTF-8
# Ciphertext: Base64(IV + EncryptedData)
#

set -Eeuo pipefail

export LC_ALL=C

# Check dependencies
for cmd in openssl base64 od dd tail mktemp; do
    if ! command -v "$cmd" >/dev/null 2>&1; then
        echo "ERROR: Missing dependency: $cmd"
        exit 1
    fi
done

# Temporary directory
TMP_DIR=$(mktemp -d)
trap 'rm -rf "$TMP_DIR"' EXIT

# Convert binary to hexadecimal
to_hex() {
    od -An -v -tx1 | tr -d ' \n'
}

# Read secret
read -rsp "请输入 AES 密钥: " SECRET
echo

if [[ -z "$SECRET" ]]; then
    echo "ERROR: 密钥不能为空"
    exit 1
fi

# Validate AES key length (UTF-8 bytes)
KEY_LENGTH=$(printf '%s' "$SECRET" | wc -c | tr -d ' ')

case "$KEY_LENGTH" in
    16) AES_TYPE="aes-128-cbc" ;;
    24) AES_TYPE="aes-192-cbc" ;;
    32) AES_TYPE="aes-256-cbc" ;;
    *)
        echo "ERROR: AES 密钥长度必须为 16、24 或 32 字节"
        echo "当前密钥长度: ${KEY_LENGTH} 字节"
        exit 1
        ;;
esac

KEY_HEX=$(printf '%s' "$SECRET" | to_hex)

echo
echo "请选择操作："
echo "1. 加密（明文 -> 密文）"
echo "2. 解密（密文 -> 明文）"
echo

read -rp "请输入操作 [1/2]: " ACTION

case "$ACTION" in
    1)
        echo
        read -rsp "请输入明文: " PLAINTEXT
        echo

        # Generate random 16-byte IV
        IV_HEX=$(openssl rand -hex 16)

        # Encrypt
        if ! printf '%s' "$PLAINTEXT" |
            openssl enc "-$AES_TYPE" \
                -K "$KEY_HEX" \
                -iv "$IV_HEX" \
                -out "$TMP_DIR/ciphertext"; then
            echo "ERROR: 加密失败"
            exit 1
        fi

        # Combine IV + ciphertext
        printf '%s' "$IV_HEX" | xxd -r -p > "$TMP_DIR/output"
        cat "$TMP_DIR/ciphertext" >> "$TMP_DIR/output"

        # Base64 encode
        echo
        echo "========== 加密结果 =========="
        base64 -w 0 "$TMP_DIR/output"
        echo
        echo "=============================="
        ;;

    2)
        echo
        read -rp "请输入 Base64 密文: " CIPHERTEXT

        # Base64 decode
        if ! printf '%s' "$CIPHERTEXT" |
            base64 -d > "$TMP_DIR/input"; then
            echo "ERROR: Base64 解码失败"
            exit 1
        fi

        # Validate ciphertext length
        INPUT_SIZE=$(wc -c < "$TMP_DIR/input" | tr -d ' ')

        if (( INPUT_SIZE < 32 || INPUT_SIZE % 16 != 0 )); then
            echo "ERROR: 密文长度不合法"
            exit 1
        fi

        # Extract IV (first 16 bytes)
        dd if="$TMP_DIR/input" \
            of="$TMP_DIR/iv" \
            bs=16 count=1 status=none

        IV_HEX=$(to_hex < "$TMP_DIR/iv")

        # Extract encrypted data
        tail -c +17 "$TMP_DIR/input" > "$TMP_DIR/ciphertext"

        # Decrypt
        if ! openssl enc "-$AES_TYPE" -d \
            -K "$KEY_HEX" \
            -iv "$IV_HEX" \
            -in "$TMP_DIR/ciphertext" \
            -out "$TMP_DIR/plaintext"; then
            echo "ERROR: 解密失败，请检查密钥或密文"
            exit 1
        fi

        echo
        echo "========== 解密结果 =========="
        cat "$TMP_DIR/plaintext"
        echo
        echo "=============================="
        ;;

    *)
        echo "ERROR: 不支持的操作"
        exit 1
        ;;
esac
