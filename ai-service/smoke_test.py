"""一键冒烟测试：起服务后跑 /health + /api/ai/estimate，验证 DeepSeek 连通与 Agent 全流程。

用法（先另开终端启动 uvicorn app.main:app --port 8000）：
    .venv/Scripts/python.exe smoke_test.py
"""
import json

import requests

BASE = "http://127.0.0.1:8000"


def main() -> None:
    # 1) 健康检查
    h = requests.get(f"{BASE}/health", timeout=10)
    print("[health]", h.status_code, h.text)

    # 2) 真实估价（信息充足，应直接出价）
    payload = {
        "title": "iPhone 14 Pro 256G 国行",
        "description": "95新，无拆修，电池健康91%，屏幕无划痕，配件齐全（原装充电线、包装盒、发票都在）",
        "category": "手机",
        "brand": "苹果",
        "model": "iPhone 14 Pro",
        "condition": "95新",
        "original_price": 8999,
        "flaws": "无明显瑕疵",
    }
    r = requests.post(f"{BASE}/api/ai/estimate", json=payload, timeout=120)
    print("[estimate]", r.status_code)
    print(json.dumps(r.json(), ensure_ascii=False, indent=2))

    # 3) 信息不足（应触发追问，人工在环）
    r2 = requests.post(
        f"{BASE}/api/ai/estimate",
        json={"title": "一个闲置物品", "description": "想卖了"},
        timeout=120,
    )
    print("[need-more-info]", r2.status_code)
    print(json.dumps(r2.json(), ensure_ascii=False, indent=2))


if __name__ == "__main__":
    main()
