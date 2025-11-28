#!/usr/bin/env bash
# run.sh - automate compilation, testing, and experiments
# produces results.csv (ensures not to override the reported CSV)
# generates the columns: ID, N, S, G, Algorithm, Cost, Nodes

# compiles the program
javac -d bin -sourcepath src src/**/*.java src/*.java

# algorithms to run
algorithms=(DFS BFS UCS BestF AStar SMAStar BDDFS BDBFS BDUCS BDBestF BDAStar BDSMAStar)


# run the required experiments

# header
echo "ID,N,S,G,Algorithm,Cost,Nodes" > results.csv

for id in {1..10}; do
    case $id in
        1)  N=5;  S="2:0";   G="2:135";;
        2)  N=5;  S="1:180"; G="4:180";;
        3)  N=5;  S="1:315"; G="4:45";;
        4)  N=5;  S="3:90";  G="0:0";;
        5)  N=8;  S="1:135"; G="5:315";;
        6)  N=8;  S="4:0";   G="7:90";;
        7)  N=8;  S="6:270"; G="0:45";;
        8)  N=10; S="9:225"; G="2:45";;
        9)  N=10; S="2:45";  G="9:225";;
        10) N=10; S="7:270"; G="7:90";;
    esac

    for alg in "${algorithms[@]}"; do
        # run algorithm
        output=$(java -cp bin P2main "$alg" "$N" "$S" "$G")

        # parse cost (second last line) and nodes (last line)
        nodes=$(echo "$output" | tail -n1)
        cost=$(echo "$output" | tail -n2 | head -n1)

        # append to CSV
        echo "$id,$N,$S,$G,$alg,$cost,$nodes" >> results.csv
    done
    echo "Completed ID $id"

done

echo "All required experiments completed. Results in results.csv"


# run extra experiments for A Star / SMAStar and its bidirectional testing

# algorithms to run
starAlgorithms=(AStar SMAStar BDAStar BDSMAStar)

# header
echo "ID,N,S,G,Algorithm,Cost,Nodes" > BDSMAStar_results.csv

for id in {1..7}; do
    case $id in
        1)  N=5;  S="4:180"; G="4:0";;
        2)  N=6;  S="4:180"; G="4:0";;
        3)  N=7;  S="4:180"; G="4:0";;
        4)  N=8;  S="4:180"; G="4:0";;
        5)  N=9;  S="4:180"; G="4:0";;
        6)  N=10; S="4:180"; G="4:0";;
        7)  N=11; S="4:180"; G="4:0";;
    esac

    for alg in "${starAlgorithms[@]}"; do
        # run algorithm
        output=$(java -cp bin P2main "$alg" "$N" "$S" "$G")

        # parse cost (second last line) and nodes (last line)
        nodes=$(echo "$output" | tail -n1)
        cost=$(echo "$output" | tail -n2 | head -n1)

        # append to CSV
        echo "$id,$N,$S,$G,$alg,$cost,$nodes" >> BDSMAStar_results.csv
    done
    echo "Completed ID $id"

done

echo "Bidirectional SMAStar experiment completed. Results in BDSMAStar_results.csv"