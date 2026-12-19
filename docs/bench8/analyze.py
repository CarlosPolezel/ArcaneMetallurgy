"""Run from project root with Python 3.10+. No dependencies."""
import csv
from math import ceil
from pathlib import Path
from statistics import median

directory = Path(__file__).resolve().parent
samples = directory / "am-samples.csv"
groups = {}
with samples.open(encoding="utf-8") as stream:
    for row in csv.DictReader(stream):
        scenario, window = int(row["scenario"]), int(row["window"])
        assert int(row["machines"]) == [0,100,500,1000,100,500,1000][scenario]
        assert row["active"] == str(scenario >= 4).lower()
        data = tuple(int(row[k]) for k in ("tick","interval_ns","work_ns","loaded_chunks"))
        assert min(data) > 0
        groups.setdefault((scenario,window), []).append(data)
assert set(groups) == {(s,w) for s in range(7) for w in range(1,4)}

def p95(values):
    return sorted(values)[ceil(.95 * len(values))-1]

def stats(rows):
    assert rows[-1][0]-rows[0][0]+1 == len(rows)
    ns = [r[1] for r in rows]
    ms = [r[2]/1e6 for r in rows]
    chunks = [r[3] for r in rows]
    assert sum(ns) >= 120e9 and sum(ns[:-1]) < 120e9
    tps = [20e9/sum(ns[i:i+20]) for i in range(0,len(ns)-19,20)]
    return ns,ms,chunks,tps

with (directory / "summary.csv").open("w", newline="",encoding="utf-8") as stream:
    writer = csv.writer(stream)
    writer.writerow("scenario,window,ticks,seconds,tps_avg,tps_median,tps_p95,mspt_median,mspt_p95,mspt_max,chunks_min,chunks_max".split(","))
    for s in range(7):
        runs = [groups[s,w] for w in range(1,4)]
        assert all(a[-1][0]+1==b[0][0] for a,b in zip(runs,runs[1:]))
        metrics = [stats(rows) for rows in runs]
        metrics.append(tuple(sum(parts,[]) for parts in zip(*metrics)))
        for w,(ns,ms,chunks,tps) in zip((1,2,3,"all"),metrics):
            seconds = sum(ns)/1e9
            values = [seconds,len(ns)/seconds,median(tps),p95(tps),median(ms),p95(ms),max(ms)]
            result = [s,w,len(ns),*(f"{v:.4f}" for v in values),min(chunks),max(chunks)]
            writer.writerow(result)
            if w=="all":
                print(*result)
