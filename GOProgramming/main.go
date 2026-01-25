package main

import (
	"fmt"
	"strconv"
	"strings"
	"sync"
	"time"
)

var wg = sync.WaitGroup{}

// Ticket Booking type of APPlication to learn GO
func main() {
	//fmt.Println("Hello World,")
	name := "Go Conference"
	var tickets uint = 50 // unit is accepts only +ve Whole number
	var selectedTickets uint
	/// the map should have same data type of key and value it does not have dynamic values
	var userDetails = make(map[string]string)

	//var bookingList [50]string //array
	var bookings []map[string]string //slices: it is a list just like in java
	greet(name)

	firstName, lastName, email := getUserInput()
	if len(firstName) < 2 || len(lastName) < 2 {
		fmt.Println("Please Enter the vaild input")
		//continue
	}
	if !strings.Contains(email, "@gmail.com") {
		fmt.Println("Please Enter vaild email ")
		//continue
	}

	fmt.Printf("Hello %v %v  Welcome to %v Booking Application\n", firstName, firstName, name)
	fmt.Println("Book your Tickets to attend ")

	fmt.Println("Number of Tickets Avaliable", tickets)
	_, err := fmt.Scanln(&selectedTickets)

	if err != nil {
		fmt.Println("Print Enter vaild Number")
		//continue

	} else if selectedTickets > tickets {
		fmt.Printf("Sorry Only %v tickets left You can not Book %d \n", tickets, selectedTickets)
		//continue
	} else {

		tickets -= selectedTickets
		//	bookingList[0] = firstName + " " + lastName
		userDetails["firstName"] = firstName
		userDetails["lastName"] = lastName
		userDetails["email"] = email
		userDetails["tickets"] = strconv.FormatUint(uint64(selectedTickets), 10)
		bookings = append(bookings, userDetails)
		wg.Add(1) // it show how many number of threads that main thread need to wait before finishing it
		go sendingTicket(firstName, lastName, selectedTickets)
		fmt.Println("You have Succesfully Booked", selectedTickets, " Tickets")
		fmt.Printf("Thank you %v %v for Booking %v tickets. You will receive ticket at %v\n", firstName, lastName, selectedTickets, email)
		fmt.Println("Remaning Tickets Available:", tickets)
		fmt.Println(bookings)

		// fmt.Printf("Whole Array %v \n", bookingList)
		// fmt.Printf("Frist Value of Array %v \n", bookingList[0])
		// fmt.Printf("Type of Array %T\n", bookingList)
		// fmt.Printf("Array Length %v\n", len(bookingList))
		// fmt.Printf("value of Slice:%v\n", bookings)

		//fmt.Printf("These are all our booking list%v\n", getFirstNames(bookings))

	}
	wg.Wait() //telling main thread to wait for sub Threads
}

func greet(value string) {
	fmt.Printf("Welcome to the Booking Application Books your Tickets for the %v\n", value)
}

func getFirstNames(bookings []string) []string {
	firstNames := []string{}
	/// _ (underscore) to ignore a variable you dont want to use so it did not give you error

	for _, booking := range bookings {

		firstNames = append(firstNames, strings.Fields(booking)[0])

	}
	return firstNames

}
func getUserInput() (string, string, string) {
	var firstName string //this is how we create a varibale when we want to asgin it's value later it's asking data type becuuse it does not know which datatype we may assgin it
	var lastName string
	var email string
	fmt.Println("Enter your First Name")
	fmt.Scan(&firstName)

	fmt.Println("Enter your Last Name")
	fmt.Scan(&lastName)

	fmt.Println("Enter your Email")
	fmt.Scan(&email)
	return firstName, lastName, email

}
func sendingTicket(fname string, lname string, total uint) {
	time.Sleep(10 * time.Second)
	var ticket = fmt.Sprintf("%v tickets for %v %v", total, fname, lname)
	fmt.Println("Sending ticket to email", ticket)
	wg.Done() /// tell that this sub thread is done and remove the thread from it's waiting list
}
