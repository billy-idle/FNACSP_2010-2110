#!/usr/bin/env python3
"""Times the creation of ephemeris series and prints the README's Performance tables.

Run `./gradlew jar` first, then `python3 benchmark/run.py`. Needs `java` and `javac` 25 on the PATH.
"""
import argparse
import os
import pathlib
import statistics
import subprocess

ROOT = pathlib.Path(__file__).resolve().parent.parent
SIZES = (24, 1440, 44640, 525600)
PROCESSORS = (12, 2)

parser = argparse.ArgumentParser(description=__doc__.splitlines()[0])
parser.add_argument('--jvms', type=int,
                    help='fresh JVMs per figure (default: 15, or 5 for 525,600 positions); use 1 for a quick check')
args = parser.parse_args()
if args.jvms is not None and args.jvms < 1:
    parser.error('--jvms must be at least 1')

jars = list((ROOT / 'build' / 'libs').glob('*.jar'))
if len(jars) != 1:
    parser.error(f'expected one jar in build/libs, found {len(jars)}: run ./gradlew clean jar')
classes = ROOT / 'build' / 'benchmark'
subprocess.run(['javac', '-cp', jars[0], '-d', classes, ROOT / 'benchmark' / 'Bench.java'], check=True)
classpath = f'{jars[0]}{os.pathsep}{classes}'


def measure(processors, mode, positions):
    """Returns [first run, warmed up] in ms from one fresh JVM."""
    out = subprocess.check_output(
        ['java', f'-XX:ActiveProcessorCount={processors}', '-cp', classpath, 'Bench', mode, str(positions)],
        text=True)
    return [float(value) for value in out.split()]


def milliseconds(value):
    return f'{value:.0f} ms' if value >= 10 else f'{value:.2g} ms'


for processors in PROCESSORS:
    print(f'\n{processors} processors\n')
    print('| Positions | First run, sequential | First run, parallel | Warmed up, sequential | Warmed up, parallel |')
    print('|---|---|---|---|---|', flush=True)
    for positions in SIZES:
        results = {'seq': [], 'par': []}
        for _ in range(args.jvms or (5 if positions == 525600 else 15)):
            for mode, runs in results.items():  # interleaved so that drift affects both alike
                runs.append(measure(processors, mode, positions))
        cells = [milliseconds(statistics.median(run[i] for run in results[mode]))
                 for i in (0, 1) for mode in ('seq', 'par')]
        print(f'| {positions:,} | ' + ' | '.join(cells) + ' |', flush=True)
