A small ASCII game made in 4 days as a practice for Client-Server assignment in Java.

Game can be played with only **two players**!

# How to play
In the start there is a table of 40 cards. After the first shuffle 4 random cards get selected, and placed on the hand.

Players have to choose one of those 4 cards. If the card is a King - it gets eliminated, otherwise we place it on the original place where it belongs to, but open, and the one that was there should be put on the hand with the face down. 

Winning conditions:
* all cards have been uncovered <- victory
* if all Kings had been removed <- loss
* if the hand is clear from the cards <- loss

---

### Dependencies
* java >= 21
* gradle >= 9.6.1

### Usage
To build and run the project:
```bash
$ ./gradlew build
// for the server
$ ./gradlew runServer
// for the client
$ ./gradlew runClient
```
---

Server listens on port **6767**.

Enjoy the game!