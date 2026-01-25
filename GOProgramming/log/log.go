package main

import (
	"fmt"
	"strings"
	"sync"
)

func main() {
	logs := []string{
		"Info: your has been",
		"ERROR: DATABASE CONNECTION failed",
		"INFO: Page loaded",
		"ERROR: Unauthorized access",
		"WARN: Memory usage high",
	}

	wg := sync.WaitGroup{}
	errorChannel := make(chan string)

	for _, log := range logs {
		wg.Add(1)
		go processLogs(log, &wg, errorChannel)

	}
	go func() {
		wg.Wait()
		close(errorChannel)
	}()
	fmt.Println("Processing the logs........")
	for err := range errorChannel {
		fmt.Printf("Found error: %v\n", err)
	}
}

func processLogs(log string, wg *sync.WaitGroup, channel chan string) {
	defer wg.Done()
	if strings.Contains(log, "ERROR") {
		channel <- log
	}
	if strings.Contains(log, "WARN") {
		channel <- log
	}
}
