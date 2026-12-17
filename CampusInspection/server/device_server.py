#!/usr/bin/env python3
"""校园设备巡检 App 的本地后端。

提供两个真实 HTTP 接口：
  GET /api/classrooms
  GET /api/devices?classroom=A101
启动：
  python device_server.py [port]
默认监听 0.0.0.0:8000，模拟器通过 http://10.0.2.2:8000 访问。
"""

import json
import sys
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer
from pathlib import Path
from urllib.parse import urlparse, parse_qs

ROOT = Path(__file__).resolve().parent
DATA = json.loads((ROOT / "devices.json").read_text(encoding="utf-8"))
CLASSROOMS = {item["id"]: item for item in DATA["classrooms"]}


def classroom_summary(item):
    return {
        "id": item["id"],
        "name": item["name"],
        "building": item["building"],
        "floor": item["floor"],
    }


class Handler(BaseHTTPRequestHandler):
    def do_GET(self):
        parsed = urlparse(self.path)
        if parsed.path == "/api/classrooms":
            self.send_json(
                200,
                {"classrooms": [classroom_summary(item) for item in DATA["classrooms"]]},
            )
            return
        if parsed.path == "/api/devices":
            query = parse_qs(parsed.query)
            classroom_id = (query.get("classroom") or [""])[0]
            item = CLASSROOMS.get(classroom_id)
            if item is None:
                self.send_json(404, {"error": f"教室 {classroom_id} 不存在"})
                return
            self.send_json(
                200,
                {
                    "classroom": classroom_summary(item),
                    "devices": item["devices"],
                    "count": len(item["devices"]),
                },
            )
            return
        if parsed.path == "/api/health":
            self.send_json(200, {"status": "ok", "classrooms": len(CLASSROOMS)})
            return
        self.send_json(404, {"error": "not found"})

    def send_json(self, status, payload):
        body = json.dumps(payload, ensure_ascii=False).encode("utf-8")
        self.send_response(status)
        self.send_header("Content-Type", "application/json; charset=utf-8")
        self.send_header("Content-Length", str(len(body)))
        self.send_header("Access-Control-Allow-Origin", "*")
        self.end_headers()
        self.wfile.write(body)
        print(f"{self.command} {self.path} -> {status}")

    def log_message(self, fmt, *args):
        pass


def main():
    port = int(sys.argv[1]) if len(sys.argv) > 1 else 8000
    server = ThreadingHTTPServer(("0.0.0.0", port), Handler)
    print(f"校园设备巡检后端已启动: http://0.0.0.0:{port}")
    print("模拟器访问地址: http://10.0.2.2:%d" % port)
    print("可用接口: /api/classrooms, /api/devices?classroom=A101, /api/health")
    try:
        server.serve_forever()
    except KeyboardInterrupt:
        print("\n已停止")
        server.server_close()


if __name__ == "__main__":
    main()
