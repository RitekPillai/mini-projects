package main

import (
	"fmt"
	"net/http"
	"sync"
	"time"
)

var client = http.Client{
	Timeout: 10 * time.Second,
}

func main() {
	wg := sync.WaitGroup{}

	channel := make(chan string)
	websites := []string{
		"https://google.com",
		"https://github.com",
		"https://amazon.com",
		"https://this-site-should-fail.com",
	}

	fmt.Println("Checking the server status")
	for _, website := range websites {
		wg.Add(1)
		go sendingReq(website, &wg, channel)
	}
	go func() {
		wg.Wait()
		close(channel)
	}()
	fmt.Println("Processing the logs........")
	for err := range channel {
		fmt.Printf("Message: %v\n", err)
	}

}

func sendingReq(url string, wg *sync.WaitGroup, channel chan string) {

	resp, err := client.Get(url)
	defer wg.Done()

	if err != nil {
		result := fmt.Sprintf("Site %v has been Down! Error %v\n", url, err)
		channel <- result
		return

	}
	defer resp.Body.Close()

	if resp.StatusCode == 200 {
		result := fmt.Sprintf("Site %v is Good\n", url)
		channel <- result
	}

}
