# Flight Route Search

Uninformed and informed search algorithms for solving flight-route problems on an N×N polar grid, with bidirecitonal search too.

## Supported Algorithms
- DFS
- BFS
- UCS
- BestF Search
- A* Search
- SMA* Search
- (Optional bidirectional mode: prefix algorithm with `BD`, e.g. `BDAStar`)

## Running scripts
Run script for generating results with run.sh, please install pandas and matplotlib for python script.

## Build & Run
```sh
# Compile all classes
javac -d bin -sourcepath src src/**/*.java src/*.java

# Run the program
java -cp bin P2main <Algorithm> <GridSize> <start_d:start_angle> <goal_d:goal_angle> [no-tie]

# Run scripts
bash ./run.sh
python3 plot_results.py

# stacscheck
stacscheck /cs/studres/CS5011/Coursework/P2/Tests