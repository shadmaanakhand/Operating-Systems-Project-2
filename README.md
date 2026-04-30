# Operating-Systems-Project-2
Shadmaan Akhand and Amaaz Lakhani, OS Project 2

The goal of this project is to simulate process execution using Java threads and demonstrate synchronization with the Producer-Consumer problem. The project uses `processes.txt` as the input file for the process simulation. The first Java program creates one thread for each process and uses arrival time and burst time to simulate execution. The second Java program demonstrates synchronization using a bounded buffer, producer thread, consumer threads, mutex, and semaphores.

## Compilation
If you are using VS Code, you can run each Java file by opening the file and pressing the Run button. VS Code will compile and run the selected Java file automatically.

If you are using the terminal, compile the Java programs with this command:
```
javac *.java
```


After entering the command, you will get `.class` files from which you can run the programs using `java`.

## Input File

Make a file named `processes.txt` in the same directory as `ProcessThreadSimulator.java`. The text file should have this format:
```
PID Arrival_Time Burst_Time Priority
X    X            X          X
```

- The row with "PID  Arrival_Time  Burst_Time  Priority" are the names of the columns
- The `X` underneath each column is where you will place information for each process

## How to use

There are two ways to run the project.

If you are using VS Code, open the Java file you want to run and press the Run button.

To run the process thread simulation in VS Code, open:
```
ProcessThreadSimulator.java
```

To run the Producer-Consumer synchronization in VS Code, open:
```
ProducerConsumer.java
```


If you are using the terminal, run the process thread simulation with this command:
```
java ProcessThreadSimulator
```


To run the Producer-Consumer synchronization demo with the terminal, use this command:
```
java ProducerConsumer
```



## Outputs

Outputs depend on which Java program is run, and will look like this:

- For `ProcessThreadSimulator`, the output will include the loaded processes, when each process thread is created, when each process starts executing, when each process finishes executing, and a final message showing that all processes have completed.
- For `ProducerConsumer`, the output will include the buffer size, number of producers, number of consumers, when threads wait, when they acquire the mutex lock, when items are produced or consumed, when the lock is released, and when all producer and consumer threads finish.

