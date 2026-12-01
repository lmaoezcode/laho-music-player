#!/usr/bin/env python3
# SPDX-FileCopyrightText: 2026 LamHoang (LaHo Music Player)
# SPDX-License-Identifier: GPL-3.0-or-later
"""Tính accuracy, Wilson 95% CI và p-value nhị thức một phía cho dữ liệu ABX.

Dùng: python docs/thesis/scripts/eval_abx.py docs/thesis/eval/abx_results.csv
Chỉ dùng thư viện chuẩn Python. Dòng excluded=1/true/yes bị loại; correct trống bị bỏ qua.
"""

import csv
import math
import sys
from collections import defaultdict


VALID_CONDITIONS = {"usb", "peq"}
TRUE_VALUES = {"1", "true", "yes", "y", "co", "có"}


def binomial_tail(k, n):
    """P(X >= k), X ~ Binomial(n, 0.5), exact for the small planned sample."""
    if not 0 <= k <= n:
        raise ValueError("k must be between 0 and n")
    return sum(math.comb(n, i) for i in range(k, n + 1)) / (2**n)


def wilson(k, n, z=1.959963984540054):
    if n == 0:
        return (0.0, 0.0)
    p = k / n
    denominator = 1 + z * z / n
    centre = (p + z * z / (2 * n)) / denominator
    margin = z * math.sqrt(p * (1 - p) / n + z * z / (4 * n * n)) / denominator
    return max(0.0, centre - margin), min(1.0, centre + margin)


def fisher_pvalue(pvalues):
    """Fisher combined p; chi-square survival is closed form for df=2*len(pvalues)."""
    if not pvalues:
        return None
    statistic = -2 * sum(math.log(max(p, sys.float_info.min)) for p in pvalues)
    x = statistic / 2
    survival = math.exp(-x) * sum(x**j / math.factorial(j) for j in range(len(pvalues)))
    return min(1.0, survival)


def load(path):
    rows = []
    excluded = incomplete = 0
    with open(path, encoding="utf-8-sig", newline="") as handle:
        reader = csv.DictReader(handle)
        required = {"participant_id", "condition", "correct"}
        missing = required - set(reader.fieldnames or [])
        if missing:
            raise ValueError("Thiếu cột: " + ", ".join(sorted(missing)))
        for line, row in enumerate(reader, 2):
            if row.get("excluded", "").strip().lower() in TRUE_VALUES:
                excluded += 1
                continue
            raw = row.get("correct", "").strip()
            if raw == "":
                incomplete += 1
                continue
            if raw not in {"0", "1"}:
                raise ValueError(f"Dòng {line}: correct phải là 0 hoặc 1")
            participant = row.get("participant_id", "").strip()
            condition = row.get("condition", "").strip().lower()
            if not participant:
                raise ValueError(f"Dòng {line}: participant_id trống")
            if condition not in VALID_CONDITIONS:
                raise ValueError(f"Dòng {line}: condition phải là usb hoặc peq")
            x_is = row.get("x_is", "").strip().upper()
            response = row.get("response", "").strip().upper()
            if x_is and response:
                if x_is not in {"A", "B"} or response not in {"A", "B"}:
                    raise ValueError(f"Dòng {line}: x_is/response phải là A hoặc B")
                expected = int(x_is == response)
                if expected != int(raw):
                    raise ValueError(f"Dòng {line}: correct không khớp x_is và response")
            rows.append((participant, condition, int(raw)))
    return rows, excluded, incomplete


def result(label, values):
    n = len(values)
    k = sum(values)
    low, high = wilson(k, n)
    p = binomial_tail(k, n)
    print(
        f"{label}: {k}/{n} = {k / n:.1%}; "
        f"KTC Wilson 95% [{low:.1%}, {high:.1%}]; p một phía = {p:.6g}"
    )
    return p


def main():
    sys.stdout.reconfigure(encoding="utf-8")
    if len(sys.argv) != 2:
        sys.exit(__doc__)
    try:
        rows, excluded, incomplete = load(sys.argv[1])
    except (OSError, ValueError) as error:
        sys.exit(f"Lỗi: {error}")
    if not rows:
        sys.exit("Không có lượt hợp lệ để phân tích.")

    by_person_condition = defaultdict(list)
    by_condition = defaultdict(list)
    for participant, condition, correct in rows:
        by_person_condition[(participant, condition)].append(correct)
        by_condition[condition].append(correct)

    print(f"Lượt hợp lệ: {len(rows)}; loại trước phân tích: {excluded}; chưa hoàn tất: {incomplete}")
    print("Ngưỡng: alpha thô 0,05; Bonferroni cho 2 condition: 0,025\n")

    individual_p = defaultdict(list)
    for (participant, condition), values in sorted(by_person_condition.items()):
        p = result(f"Người {participant} / {condition}", values)
        individual_p[condition].append(p)

    print("\n== Cả nhóm theo condition ==")
    for condition in sorted(by_condition):
        pooled = result(f"Gộp lượt / {condition}", by_condition[condition])
        combined = fisher_pvalue(individual_p[condition])
        verdict = "có" if pooled < 0.025 and combined is not None and combined < 0.025 else "chưa có"
        print(f"Fisher gộp p theo người / {condition} = {combined:.6g}; {verdict} bằng chứng ở alpha=0,025")

    print("\n== Mô tả toàn bộ dữ liệu (không dùng để thay kết luận riêng từng condition) ==")
    result("Tất cả condition", [correct for _, _, correct in rows])


if __name__ == "__main__":
    main()

