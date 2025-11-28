#!/usr/bin/env python3
"""
plot_results.py (extended for BDSMAStar dataset)

Reads:
  - results_reported.csv
  - BDSMAStar_results.csv

Generates grouped bar charts:
  1) cost_vs_id.png                   — solution cost vs. test ID (all algos, main dataset)
  2) nodes_vs_id.png                  — nodes expanded vs. test ID (all algos, main dataset)
  3) cost_vs_id_no_dfs.png            — solution cost vs. test ID (main dataset, no DFS)
  4) nodes_vs_id_selected.png         — nodes expanded vs. test ID (AStar/SMAStar/BDAStar/BDSMAStar)
  5) cost_vs_id_bdsmastar.png         — solution cost vs. test ID (BDSMAStar_results.csv)
  6) nodes_vs_id_bdsmastar.png        — nodes expanded vs. test ID (BDSMAStar_results.csv)

Saves plots into the 'plots_reported' directory.
"""

import os
import pandas as pd
import matplotlib.pyplot as plt

# Configuration
DATA_MAIN = 'results_reported.csv'
DATA_BDS = 'BDSMAStar_results_reported.csv'
OUTPUT_DIR = 'plots_reported'

def ensure_output_dir(path):
    if not os.path.isdir(path):
        os.makedirs(path, exist_ok=True)

def load_and_clean_data(csv_path):
    df = pd.read_csv(csv_path)
    df['Cost'] = pd.to_numeric(df['Cost'], errors='coerce').fillna(0.0)
    df['Nodes'] = pd.to_numeric(df['Nodes'], errors='coerce').fillna(0).astype(int)
    return df

def pivot_metrics(df, metric, algo_order):
    pivot = df.pivot(index='ID', columns='Algorithm', values=metric)
    pivot = pivot.reindex(columns=algo_order, fill_value=0)
    pivot.sort_index(inplace=True)
    return pivot

def plot_grouped_bars(pivot_df, ylabel, title, output_path):
    algos = pivot_df.columns.tolist()
    ids = pivot_df.index.tolist()
    n_ids = len(ids)
    n_algos = len(algos)

    x = range(n_ids)
    total_width = 0.8
    width = total_width / n_algos
    offsets = [(i - (n_algos-1)/2) * width for i in range(n_algos)]

    plt.figure()
    for offset, algo in zip(offsets, algos):
        plt.bar([xi + offset for xi in x], pivot_df[algo], width=width, label=algo)
    plt.xlabel('Test Case ID')
    plt.ylabel(ylabel)
    plt.title(title)
    plt.xticks(x, ids)
    plt.legend()
    plt.grid(axis='y', linestyle='--', alpha=0.5)
    plt.tight_layout()
    plt.savefig(output_path)
    plt.close()

def main():
    ensure_output_dir(OUTPUT_DIR)

    # Main dataset
    df = load_and_clean_data(DATA_MAIN)
    algo_order = list(df['Algorithm'].unique())

    plot_grouped_bars(
        pivot_metrics(df, 'Cost', algo_order),
        'Path Cost',
        'Solution Cost vs. Test Case',
        os.path.join(OUTPUT_DIR, 'cost_vs_id.png')
    )
    plot_grouped_bars(
        pivot_metrics(df, 'Nodes', algo_order),
        'Nodes Expanded',
        'Nodes Expanded vs. Test Case',
        os.path.join(OUTPUT_DIR, 'nodes_vs_id.png')
    )

    # Main dataset, cost without DFS
    cost_no_dfs = pivot_metrics(df, 'Cost', algo_order).drop(columns=['DFS'], errors='ignore')
    plot_grouped_bars(
        cost_no_dfs,
        'Path Cost',
        'Solution Cost vs. Test Case (no DFS)',
        os.path.join(OUTPUT_DIR, 'cost_vs_id_no_dfs.png')
    )

    # Main dataset, selected nodes
    selected = ['AStar', 'SMAStar', 'BDAStar', 'BDSMAStar']
    nodes_sel = pivot_metrics(df, 'Nodes', algo_order).reindex(columns=selected, fill_value=0)
    plot_grouped_bars(
        nodes_sel,
        'Nodes Expanded',
        'Nodes Expanded vs. Test Case (AStar, SMAStar, BDAStar, BDSMAStar)',
        os.path.join(OUTPUT_DIR, 'nodes_vs_id_selected.png')
    )

    # BDSMAStar dataset
    df_bds = load_and_clean_data(DATA_BDS)
    order_bds = list(df_bds['Algorithm'].unique())

    plot_grouped_bars(
        pivot_metrics(df_bds, 'Cost', order_bds),
        'Path Cost',
        'Solution Cost vs. Test Case (BDSMAStar_results)',
        os.path.join(OUTPUT_DIR, 'cost_vs_id_bdsmastar.png')
    )
    plot_grouped_bars(
        pivot_metrics(df_bds, 'Nodes', order_bds),
        'Nodes Expanded',
        'Nodes Expanded vs. Test Case (BDSMAStar_results)',
        os.path.join(OUTPUT_DIR, 'nodes_vs_id_bdsmastar.png')
    )

    print(f"All charts saved in '{OUTPUT_DIR}/'")

if __name__ == '__main__':
    main()

