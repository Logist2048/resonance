#!/usr/bin/env python3
"""Minimal RCON client for the Resonance dev server integration checks."""
import argparse
import socket
import struct
import sys

AUTH_TYPE = 3
COMMAND_TYPE = 2


def pack(request_id, packet_type, payload):
    body = struct.pack("<ii", request_id, packet_type) + payload.encode("utf-8") + b"\x00\x00"
    return struct.pack("<i", len(body)) + body


def read_packet(sock):
    raw_length = sock.recv(4)
    if len(raw_length) < 4:
        raise ConnectionError("server closed the connection")
    length = struct.unpack("<i", raw_length)[0]
    data = b""
    while len(data) < length:
        chunk = sock.recv(length - len(data))
        if not chunk:
            raise ConnectionError("server closed the connection")
        data += chunk
    request_id, packet_type = struct.unpack("<ii", data[:8])
    return request_id, packet_type, data[8:-2].decode("utf-8", errors="replace")


def run(host, port, password, command, timeout):
    with socket.create_connection((host, port), timeout=timeout) as sock:
        sock.settimeout(timeout)
        sock.sendall(pack(1, AUTH_TYPE, password))
        request_id, _, _ = read_packet(sock)
        if request_id == -1:
            raise PermissionError("RCON authentication failed")
        sock.sendall(pack(2, COMMAND_TYPE, command))
        _, _, payload = read_packet(sock)
        return payload


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("command")
    parser.add_argument("--host", default="127.0.0.1")
    parser.add_argument("--port", type=int, default=25575)
    parser.add_argument("--password", default="resonance")
    parser.add_argument("--timeout", type=float, default=30.0)
    args = parser.parse_args()
    try:
        output = run(args.host, args.port, args.password, args.command, args.timeout)
    except Exception as error:
        print(f"RCON error: {error}", file=sys.stderr)
        return 1
    print(output)
    return 0


if __name__ == "__main__":
    sys.exit(main())
