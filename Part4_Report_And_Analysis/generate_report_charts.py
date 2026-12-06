import os
import matplotlib
matplotlib.use('Agg')
import matplotlib.pyplot as plt
import numpy as np

# Set high-quality styling
plt.rcParams['font.sans-serif'] = 'DejaVu Sans'
plt.rcParams['axes.edgecolor'] = '#CCCCCC'
plt.rcParams['axes.linewidth'] = 0.8

class Process:
    def __init__(self, name, arrival, burst, priority):
        self.name = name
        self.arrival = arrival
        self.burst = burst
        self.remaining = burst
        self.priority = priority
        self.effective_priority = priority
        self.finish_time = 0
        self.start_time = -1
        self.tier2_arrival_time = -1
        self.current_tier = 1

def run_acs(proc_data, Q, CS, aging_interval=4):
    procs = [Process(*p) for p in proc_data]
    unvisited = sorted(procs, key=lambda p: p.arrival)
    tier1 = []
    tier2 = []
    completed = []
    t = 0
    running = None
    running_tier = 0
    quantum_used = 0
    cs_remaining = 0
    next_proc = None
    next_tier = 0
    busy_time = 0
    cs_total_time = 0

    while len(completed) < len(procs):
        arrived = [p for p in unvisited if p.arrival == t]
        for p in arrived:
            tier1.append(p)
            unvisited.remove(p)

        for p in tier2:
            wait_t = t - p.tier2_arrival_time
            aging = (wait_t // aging_interval) if aging_interval > 0 else 0
            p.effective_priority = p.priority - aging

        if cs_remaining > 0:
            cs_total_time += 1
            cs_remaining -= 1
            if cs_remaining == 0:
                running = next_proc
                running_tier = next_tier
                quantum_used = 0
                if running.start_time == -1:
                    running.start_time = t + 1
            t += 1
            continue

        if running is None:
            if tier1:
                cand = tier1.pop(0)
                cand_tier = 1
            elif tier2:
                tier2.sort(key=lambda p: (p.effective_priority, p.arrival, p.name))
                cand = tier2.pop(0)
                cand_tier = 2
            else:
                cand = None

            if cand is not None:
                if CS > 0 and t > 0:
                    cs_remaining = CS
                    next_proc = cand
                    next_tier = cand_tier
                    cs_total_time += 1
                    cs_remaining -= 1
                    if cs_remaining == 0:
                        running = next_proc
                        running_tier = next_tier
                        quantum_used = 0
                        if running.start_time == -1:
                            running.start_time = t + 1
                    t += 1
                    continue
                else:
                    running = cand
                    running_tier = cand_tier
                    quantum_used = 0
                    if running.start_time == -1:
                        running.start_time = t

        if running is not None:
            busy_time += 1
            running.remaining -= 1
            quantum_used += 1
            t += 1

            if running.remaining == 0:
                running.finish_time = t
                completed.append(running)
                running = None
                running_tier = 0
                quantum_used = 0
            elif running_tier == 1 and quantum_used == Q:
                running.tier2_arrival_time = t
                running.current_tier = 2
                tier2.append(running)
                running = None
                running_tier = 0
                quantum_used = 0
        else:
            t += 1

    total_time = t
    avg_turnaround = float(np.mean([p.finish_time - p.arrival for p in procs]))
    avg_waiting = float(np.mean([(p.finish_time - p.arrival) - p.burst for p in procs]))
    avg_response = float(np.mean([p.start_time - p.arrival for p in procs]))
    cpu_util = (busy_time / total_time * 100.0) if total_time > 0 else 0
    return avg_turnaround, avg_waiting, avg_response, cpu_util

def run_sjf(proc_data, CS=0):
    procs = [Process(*p) for p in proc_data]
    unvisited = sorted(procs, key=lambda p: p.arrival)
    ready = []
    completed = []
    running = None
    cs_remaining = 0
    next_proc = None
    t = 0
    busy_time = 0

    while len(completed) < len(procs):
        arrived = [p for p in unvisited if p.arrival == t]
        for p in arrived:
            ready.append(p)
            unvisited.remove(p)

        if running is not None and ready:
            ready.sort(key=lambda p: (p.remaining, p.arrival, p.name))
            if ready[0].remaining < running.remaining:
                preempted = running
                next_proc = ready.pop(0)
                ready.append(preempted)
                running = None
                if CS > 0:
                    cs_remaining = CS
                    cs_remaining -= 1
                    if cs_remaining == 0:
                        running = next_proc
                        if running.start_time == -1: running.start_time = t + 1
                    t += 1
                    continue
                else:
                    running = next_proc
                    if running.start_time == -1: running.start_time = t

        if cs_remaining > 0:
            cs_remaining -= 1
            if cs_remaining == 0:
                running = next_proc
                if running.start_time == -1: running.start_time = t + 1
            t += 1
            continue

        if running is None:
            if ready:
                ready.sort(key=lambda p: (p.remaining, p.arrival, p.name))
                cand = ready.pop(0)
                if CS > 0 and t > 0:
                    cs_remaining = CS
                    next_proc = cand
                    cs_remaining -= 1
                    if cs_remaining == 0:
                        running = next_proc
                        if running.start_time == -1: running.start_time = t + 1
                    t += 1
                    continue
                else:
                    running = cand
                    if running.start_time == -1: running.start_time = t

        if running is not None:
            busy_time += 1
            running.remaining -= 1
            t += 1
            if running.remaining == 0:
                running.finish_time = t
                completed.append(running)
                running = None
        else:
            t += 1

    avg_turnaround = float(np.mean([p.finish_time - p.arrival for p in procs]))
    avg_waiting = float(np.mean([(p.finish_time - p.arrival) - p.burst for p in procs]))
    avg_response = float(np.mean([p.start_time - p.arrival for p in procs]))
    cpu_util = (busy_time / t * 100.0) if t > 0 else 0
    return avg_turnaround, avg_waiting, avg_response, cpu_util

out_dir = os.path.join(os.path.dirname(os.path.abspath(__file__)), 'figures')
os.makedirs(out_dir, exist_ok=True)

# Datasets
tc1 = [('P1', 0, 4, 2), ('P2', 1, 7, 3), ('P3', 3, 2, 1)]
tc2 = [('P1', 0, 5, 4), ('P2', 1, 6, 2), ('P3', 4, 4, 3)]
tc3 = [('C1-Web', 0, 3, 2), ('C2-PyTorch', 1, 10, 4), ('C3-API', 2, 2, 1), ('C4-DBBackup', 4, 8, 5), ('C5-Metrics', 6, 3, 3)]

q_vals = [1, 2, 3, 4, 5, 6, 7, 8]
cs_vals = [0, 1, 2, 3]
colors = ['#2980b9', '#27ae60', '#e67e22', '#e74c3c']
markers = ['o', 's', '^', 'D']

# 1. Graph: Relation between CS and Q on Average Waiting Time
fig, (ax1, ax2) = plt.subplots(1, 2, figsize=(14, 5.5), dpi=300)
for i, cs in enumerate(cs_vals):
    wt_tc1 = [run_acs(tc1, q, cs)[1] for q in q_vals]
    ax1.plot(q_vals, wt_tc1, color=colors[i], marker=markers[i], linewidth=2.2, label=f'CS = {cs}')

ax1.set_title('Test Case 1: Effect of Quantum (Q) & CS on Avg Waiting Time', fontsize=12, fontweight='bold', pad=10)
ax1.set_xlabel('Time Quantum (Q)', fontsize=11, fontweight='bold')
ax1.set_ylabel('Average Waiting Time (time units)', fontsize=11, fontweight='bold')
ax1.grid(True, linestyle='--', alpha=0.6)
ax1.legend(frameon=True, facecolor='white', framealpha=0.9)

for i, cs in enumerate(cs_vals):
    wt_tc2 = [run_acs(tc2, q, cs)[1] for q in q_vals]
    ax2.plot(q_vals, wt_tc2, color=colors[i], marker=markers[i], linewidth=2.2, label=f'CS = {cs}')

ax2.set_title('Test Case 2: Effect of Quantum (Q) & CS on Avg Waiting Time', fontsize=12, fontweight='bold', pad=10)
ax2.set_xlabel('Time Quantum (Q)', fontsize=11, fontweight='bold')
ax2.set_ylabel('Average Waiting Time (time units)', fontsize=11, fontweight='bold')
ax2.grid(True, linestyle='--', alpha=0.6)
ax2.legend(frameon=True, facecolor='white', framealpha=0.9)

plt.tight_layout()
plt.savefig(os.path.join(out_dir, 'cs_q_waiting_time.png'), dpi=300)
plt.close()

# 2. Graph: Relation between CS and Q on Average Turnaround Time
fig, (ax1, ax2) = plt.subplots(1, 2, figsize=(14, 5.5), dpi=300)
for i, cs in enumerate(cs_vals):
    tt_tc1 = [run_acs(tc1, q, cs)[0] for q in q_vals]
    ax1.plot(q_vals, tt_tc1, color=colors[i], marker=markers[i], linewidth=2.2, label=f'CS = {cs}')

ax1.set_title('Test Case 1: Effect of Quantum (Q) & CS on Avg Turnaround Time', fontsize=12, fontweight='bold', pad=10)
ax1.set_xlabel('Time Quantum (Q)', fontsize=11, fontweight='bold')
ax1.set_ylabel('Average Turnaround Time (time units)', fontsize=11, fontweight='bold')
ax1.grid(True, linestyle='--', alpha=0.6)
ax1.legend(frameon=True, facecolor='white', framealpha=0.9)

for i, cs in enumerate(cs_vals):
    tt_tc2 = [run_acs(tc2, q, cs)[0] for q in q_vals]
    ax2.plot(q_vals, tt_tc2, color=colors[i], marker=markers[i], linewidth=2.2, label=f'CS = {cs}')

ax2.set_title('Test Case 2: Effect of Quantum (Q) & CS on Avg Turnaround Time', fontsize=12, fontweight='bold', pad=10)
ax2.set_xlabel('Time Quantum (Q)', fontsize=11, fontweight='bold')
ax2.set_ylabel('Average Turnaround Time (time units)', fontsize=11, fontweight='bold')
ax2.grid(True, linestyle='--', alpha=0.6)
ax2.legend(frameon=True, facecolor='white', framealpha=0.9)

plt.tight_layout()
plt.savefig(os.path.join(out_dir, 'cs_q_turnaround_time.png'), dpi=300)
plt.close()

# 3. Graph: Trade-off of Tier 2 Demotion - CPU Utilization vs Response Time
fig, ax = plt.subplots(figsize=(8.5, 5.5), dpi=300)
q_range = [1, 2, 3, 4, 5, 6, 7, 8, 10, 12]
cpu_utils = []
resp_times = []

for q in q_range:
    _, _, resp, util = run_acs(tc3, Q=q, CS=1)
    cpu_utils.append(util)
    resp_times.append(resp)

ax.plot(q_range, cpu_utils, color='#d35400', marker='o', linewidth=2.5, label='CPU Utilization (%)')
ax.set_xlabel('Round Robin Time Quantum (Q)', fontsize=12, fontweight='bold')
ax.set_ylabel('CPU Utilization (%)', color='#d35400', fontsize=12, fontweight='bold')
ax.tick_params(axis='y', labelcolor='#d35400')
ax.grid(True, linestyle=':', alpha=0.6)

ax2 = ax.twinx()
ax2.plot(q_range, resp_times, color='#2980b9', marker='s', linewidth=2.5, linestyle='--', label='Avg Response Time')
ax2.set_ylabel('Average Response Time (time units)', color='#2980b9', fontsize=12, fontweight='bold')
ax2.tick_params(axis='y', labelcolor='#2980b9')

plt.title('Trade-Off: CPU Utilization vs Response Time as Quantum (Q) Increases', fontsize=13, fontweight='bold', pad=12)
plt.tight_layout()
plt.savefig(os.path.join(out_dir, 'cpu_util_vs_response_time.png'), dpi=300)
plt.close()

# 4. Graph: Preemptive SJF vs Adaptive Container Scheduler (ACS)
fig, ax = plt.subplots(figsize=(9, 5.5), dpi=300)
cases = ['Test Case 1\n(Q=3, CS=0)', 'Test Case 2\n(Q=3, CS=1)', 'Test Case 3\n(Cloud Mixed)']
sjf_turnaround = [run_sjf(tc1, CS=0)[0], run_sjf(tc2, CS=1)[0], run_sjf(tc3, CS=1)[0]]
acs_turnaround = [run_acs(tc1, Q=3, CS=0)[0], run_acs(tc2, Q=3, CS=1)[0], run_acs(tc3, Q=3, CS=1)[0]]

sjf_waiting = [run_sjf(tc1, CS=0)[1], run_sjf(tc2, CS=1)[1], run_sjf(tc3, CS=1)[1]]
acs_waiting = [run_acs(tc1, Q=3, CS=0)[1], run_acs(tc2, Q=3, CS=1)[1], run_acs(tc3, Q=3, CS=1)[1]]

x = np.arange(len(cases))
width = 0.2

rects1 = ax.bar(x - 1.5*width, sjf_turnaround, width, label='SJF Avg Turnaround', color='#3498db')
rects2 = ax.bar(x - 0.5*width, acs_turnaround, width, label='ACS Avg Turnaround', color='#2980b9')
rects3 = ax.bar(x + 0.5*width, sjf_waiting, width, label='SJF Avg Waiting', color='#2ecc71')
rects4 = ax.bar(x + 1.5*width, acs_waiting, width, label='ACS Avg Waiting', color='#27ae60')

ax.set_ylabel('Time Units', fontsize=12, fontweight='bold')
ax.set_title('Performance Comparison: Preemptive SJF vs ACS across Workloads', fontsize=13, fontweight='bold', pad=12)
ax.set_xticks(x)
ax.set_xticklabels(cases, fontsize=10, fontweight='bold')
ax.legend(frameon=True, facecolor='white', framealpha=0.95)
ax.grid(True, axis='y', linestyle='--', alpha=0.5)

for rects in [rects1, rects2, rects3, rects4]:
    for bar in rects:
        yval = bar.get_height()
        ax.text(bar.get_x() + bar.get_width()/2.0, yval + 0.3, f'{yval:.1f}', ha='center', va='bottom', fontsize=9)

plt.tight_layout()
plt.savefig(os.path.join(out_dir, 'sjf_vs_acs_comparison.png'), dpi=300)
plt.close()

print('All 4 analysis figures successfully generated in figures/')
