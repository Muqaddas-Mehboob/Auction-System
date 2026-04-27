import java.util.Scanner;

public class AuctionSystemTester {

    public static void main(String[] args) {

        AuctionSystem auctionSystem = new AuctionSystem();
        Scanner sc = new Scanner(System.in);
        char choice;

        do {
            System.out.println("\n=============================");
            System.out.println("  Auction System Menu");
            System.out.println("=============================");
            System.out.println("1. Start Auction");
            System.out.println("2. Place Bid");
            System.out.println("3. Close Auction");
            System.out.println("4. Cancel Auction");
            System.out.println("5. Withdraw Bid");
            System.out.println("6. Get Highest Bid");
            System.out.println("7. Get Status");
            System.out.println("8. Print Log");
            System.out.println("9. Quit");
            System.out.print("Enter choice: ");

            choice = sc.next().charAt(0);

            try {
                switch (choice) {
                    case '1' -> option1(auctionSystem, sc);
                    case '2' -> option2(auctionSystem, sc);
                    case '3' -> option3(auctionSystem, sc);
                    case '4' -> option4(auctionSystem);
                    case '5' -> option5(auctionSystem, sc);
                    case '6' -> option6(auctionSystem);
                    case '7' -> option7(auctionSystem);
                    case '8' -> auctionSystem.printLog();
                    case '9' -> System.out.println("Exiting...");
                    default  -> System.out.println("Invalid choice. Please try again.");
                }
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }

        } while (choice != '9');

        sc.close();
    }

    // 1. Start Auction
    private static void option1(AuctionSystem auctionSystem, Scanner sc) {
        System.out.print("Enter initial price: ");
        double price = sc.nextDouble();

        System.out.print("Enter item name: ");
        String item = sc.next();

        System.out.print("Enter start date (yyyy-mm-dd): ");
        String start = sc.next();

        System.out.print("Enter end date (yyyy-mm-dd): ");
        String end = sc.next();

        auctionSystem.startAuction(price, item, start, end);
        System.out.println("Auction started successfully");
    }

    // 2. Place Bid
    private static void option2(AuctionSystem auctionSystem, Scanner sc) {
        System.out.print("Enter bidder name: ");
        String name = sc.next();

        System.out.print("Enter bid amount: ");
        double amount = sc.nextDouble();

        System.out.print("Enter bid date (yyyy-mm-dd): ");
        String date = sc.next();

        auctionSystem.placeBid(amount, date, name);
        System.out.println("Bid placed successfully");
    }

    // 3. Close Auction
    private static void option3(AuctionSystem auctionSystem, Scanner sc) {
        System.out.print("Enter closing date (yyyy-mm-dd): ");
        String date = sc.next();

        auctionSystem.closeAuction(date);
    }

    // 4. Cancel Auction
    private static void option4(AuctionSystem auctionSystem) {
        auctionSystem.cancelAuction();
    }

    // 5. Withdraw Bid
    private static void option5(AuctionSystem auctionSystem, Scanner sc) {
        System.out.print("Enter bidder name to withdraw: ");
        String name = sc.next();

        auctionSystem.withdrawBid(name);
    }

    // 6. Get Highest Bid
    private static void option6(AuctionSystem auctionSystem) {
        double highest = auctionSystem.getHighestBid();
        System.out.println("Current highest bid: " + highest);
    }

    // 7. Get Status
    private static void option7(AuctionSystem auctionSystem) {
        AuctionSystem.Status s = auctionSystem.getStatus();
        System.out.println("Auction status: " + s);
    }
}