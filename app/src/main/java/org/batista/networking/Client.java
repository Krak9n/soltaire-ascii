package org.batista.networking;

import org.batista.backbone.Mazzo;
import org.batista.individual.GameLogic;

import java.io.*;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.nio.ByteBuffer;
import java.nio.channels.SocketChannel;
import java.util.Scanner;

public class Client implements Serializable {
    private Socket s = null;
    private DataInputStream in = null;
    private DataOutputStream out = null;
    private SocketChannel socketChannel = null;
    private GameLogic logic;
    private Mazzo deck;

    public Client(String addr, int port) {
        int input = 0;
        Scanner reader = new Scanner(System.in);
        try {
            socketChannel = SocketChannel.open();
            socketChannel.connect(new InetSocketAddress(addr, port));

            System.out.println("Connected!\n");
            System.out.println("We are all alone on life's journey, " +
                    "held captive by the limitations of human consciousness.\n");

            logic = receiveObject(socketChannel);
            deck = logic.initialized();

            while (true) {
                if (logic.doIendIt) {
                    System.out.println("Game Over");
                    break;
                }
				System.out.println("------------------------");
                System.out.println("Round number: " + logic.roundNum);
                if ((logic.roundNum & 1) == 0) {
                    System.out.println("It's your turn. Choose one between " +
                            deck.sizeOfTheExcluded() +
                            " cards to save.");
                    input = reader.nextInt();
                    if (inputIsLessThanExcluded(input, deck)) { untilCorrect(input, deck, reader); }
                    logic.playWithOneExcluded(input);
                    logic.updateUncoveredTable();
                    logic.printUncoveredTable();
                    logic.clearTheTable();
                    logic.incrementRound();
                    sendObject(socketChannel, logic);
                } else {
                    // if not my turn - update the state ..
                    logic = receiveObject(socketChannel);
                    System.out.println("Table after opponent's move");
                    logic.updateUncoveredTable();
                    logic.printUncoveredTable();
                }
                logic.endTheGame();
            }
        } catch (IOException e) {
            System.out.println(e);
            return;
        } catch (ClassNotFoundException e) {
            throw new RuntimeException(e);
        }
    }

    private boolean inputIsLessThanExcluded(int input, Mazzo d) {
        if (input < d.sizeOfTheExcluded()) return true;
        else return false;
    }

    private void untilCorrect(int input, Mazzo decky, Scanner reader) {
        while (input > decky.sizeOfTheExcluded()) {
            System.out.println("Inserted the correct number");
            input = reader.nextInt();
        }
    }

    public void printUpdate(GameLogic l) {
        System.out.println("\nState of the table after the opponent has made a move");
        l.updateUncoveredTable();
        l.printUncoveredTable();
    }

    void sendObject(SocketChannel channel, GameLogic deck) throws IOException {
        ByteArrayOutputStream byteStream = new ByteArrayOutputStream();
        try (ObjectOutputStream objOut = new ObjectOutputStream(byteStream)) {
            objOut.writeObject(deck);
        }
        byte[] bytes = byteStream.toByteArray();

        ByteBuffer lengthBuffer = ByteBuffer.allocate(4);
        lengthBuffer.putInt(bytes.length);
        lengthBuffer.flip();
        while (lengthBuffer.hasRemaining()) {
            channel.write(lengthBuffer);
        }

        ByteBuffer dataBuffer = ByteBuffer.wrap(bytes);
        while (dataBuffer.hasRemaining()) {
            channel.write(dataBuffer);
        }
    }

    GameLogic receiveObject(SocketChannel channel) throws IOException, ClassNotFoundException {
        ByteBuffer lengthBuffer = ByteBuffer.allocate(4);
        while (lengthBuffer.hasRemaining()) {
            if (channel.read(lengthBuffer) == -1) {
                throw new EOFException("Connection closed prematurely");
            }
        }
        lengthBuffer.flip();
        int length = lengthBuffer.getInt();

        ByteBuffer dataBuffer = ByteBuffer.allocate(length);
        while (dataBuffer.hasRemaining()) {
            if (channel.read(dataBuffer) == -1) {
                throw new EOFException("Incomplete data received");
            }
        }
        dataBuffer.flip();

        byte[] bytes = new byte[length];
        dataBuffer.get(bytes);
        try (ObjectInputStream objIn = new ObjectInputStream(new ByteArrayInputStream(bytes))) {
            return (GameLogic) objIn.readObject();
        }
    }
}
