// import java.time.LocalDate;
// import java.util.ArrayList;
// import java.util.List;

// public class AuctionSystem implements InvariantCheck {

//     private Double reservePrice;
//     private Double currentBid;
//     private String bidItem;

//     private LocalDate startDate;
//     private LocalDate endDate;
//     private LocalDate auctionDate;

//     private List<Bid> bids;

//     private static class Bid {
//         double amount;
//         String bidder;
//         LocalDate date;

//         Bid(double amount, String bidder, LocalDate date) {
//             this.amount = amount;
//             this.bidder = bidder;
//             this.date = date;
//         }
//     }

//     // Constructor
//     public AuctionSystem() {
//         this.reservePrice = null;
//         this.currentBid = null;
//         this.bidItem = null;
//         this.startDate = null;
//         this.endDate = null;
//         this.auctionDate = null;
//         this.bids = new ArrayList<>();
//         invTest();
//     }

//     // invariant check
//     private void invTest() {
//         if (!inv()) {
//             throw new RuntimeException("Invariant violation!");
//         }
//     }

//     private static final double MIN_PRICE = 1000.0;

//     private boolean inPriceRange(double price) {
//         return price >= MIN_PRICE;
//     }

//     // ================= START AUCTION =================
//     public void startAuction(Double initPrice, String item, String sDate, String eDate) {

//         LocalDate start = LocalDate.parse(sDate);
//         LocalDate end = LocalDate.parse(eDate);

//         if (reservePrice != null) {
//             throw new IllegalStateException("Auction already started");
//         }

//         if (!inPriceRange(initPrice)) {
//             throw new IllegalArgumentException("Price below minimum");
//         }

//         if (end.isBefore(start)) {
//             throw new IllegalArgumentException("End date before start date");
//         }

//         reservePrice = initPrice;
//         currentBid = initPrice;
//         bidItem = item;
//         startDate = start;
//         endDate = end;

//         invTest();
//     }

//     // ================= PLACE BID =================
//     public void placeBid(Double amount, String date, String name) {

//         if (startDate == null || endDate == null) {
//             throw new IllegalStateException("Auction not started");
//         }

//         LocalDate bidDate = LocalDate.parse(date);

//         if (bidDate.isBefore(startDate) || bidDate.isAfter(endDate)) {
//             throw new IllegalArgumentException("Invalid bid date");
//         }

//         if (amount <= currentBid) {
//             throw new IllegalArgumentException("Bid too low");
//         }

//         currentBid = amount;
//         auctionDate = bidDate;
//         bids.add(new Bid(amount, name, bidDate));

//         invTest();
//     }

//     // ================= CLOSE AUCTION =================
//     public void closeAuction(String date) {

//         LocalDate closeDate = LocalDate.parse(date);

//         if (!closeDate.equals(endDate)) {
//             throw new IllegalStateException("Must close on end date");
//         }

//         if (bids.isEmpty()) {
//             System.out.println("Auction closed with no bids");
//             return;
//         }

//         Bid winner = bids.get(bids.size() - 1);

//         System.out.println("Auction Closed!");
//         System.out.println("Winner: " + winner.bidder);
//         System.out.println("Winning Bid: " + winner.amount);

//         invTest();
//     }

//     // ================= INVARIANT =================
//     @Override
//     public boolean inv() {

//         return (reservePrice == null || reservePrice >= MIN_PRICE)
//             && (currentBid == null || currentBid >= reservePrice)
//             && (startDate == null || endDate == null || !endDate.isBefore(startDate))
//             && (bids != null);
//     }
// }

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class AuctionSystem implements InvariantCheck {

    // ================= CONSTANTS =================
    private static final double MIN_PRICE = 1000.0;

    // ================= STATE =================
    private Double reservePrice;
    private Double currentBid;
    private String bidItem;

    private LocalDate startDate;
    private LocalDate endDate;
    private LocalDate auctionDate;

    private List<Bid> bids;
    private Status status;
    private List<String> log;

    // ================= STATUS ENUM =================
    public enum Status { OPEN, CLOSED }

    // ================= BID INNER CLASS =================
    private static class Bid {
        double amount;
        String bidder;
        LocalDate date;

        Bid(double amount, String bidder, LocalDate date) {
            this.amount = amount;
            this.bidder = bidder;
            this.date = date;
        }
    }

    // ================= CONSTRUCTOR =================
    // init s == s = mk_AuctionSystem(nil, nil, nil, nil, nil, nil, [], <CLOSED>, [])
    public AuctionSystem() {
        this.reservePrice = null;
        this.currentBid   = null;
        this.bidItem      = null;
        this.startDate    = null;
        this.endDate      = null;
        this.auctionDate  = null;
        this.bids         = new ArrayList<>();
        this.status       = Status.CLOSED;
        this.log          = new ArrayList<>();
        invTest();
    }

    // ================= INVARIANT =================
    @Override
    public boolean inv() {

        // rp <> nil => rp >= MIN_PRICE
        if (reservePrice != null && reservePrice < MIN_PRICE)
            return false;

        // sd <> nil and ed <> nil => sd < ed
        if (startDate != null && endDate != null && !startDate.isBefore(endDate))
            return false;

        // ad <> nil and sd <> nil and ed <> nil => sd <= ad and ad <= ed
        if (auctionDate != null && startDate != null && endDate != null) {
            if (auctionDate.isBefore(startDate) || auctionDate.isAfter(endDate))
                return false;
        }

        // rp <> nil => forall b in set elems bs & b.#2 >= rp
        if (reservePrice != null) {
            for (Bid b : bids) {
                if (b.amount < reservePrice)
                    return false;
            }
        }

        // forall i, j in set inds bs & i < j => bs(i).#2 > bs(j).#2  (descending order)
        for (int i = 0; i < bids.size() - 1; i++) {
            if (bids.get(i).amount <= bids.get(i + 1).amount)
                return false;
        }

        // bs <> [] => cb = (hd bs).#2
        if (!bids.isEmpty() && (currentBid == null || currentBid != bids.get(0).amount))
            return false;

        // bs = [] and rp <> nil => cb = rp
        if (bids.isEmpty() && reservePrice != null && !reservePrice.equals(currentBid))
            return false;

        return true;
    }

    private void invTest() {
        if (!inv()) {
            throw new RuntimeException("Invariant violation!");
        }
    }

    // ================= HELPER =================
    private boolean inPriceRange(double price) {
        return price >= MIN_PRICE;
    }

    // ================= START AUCTION =================
    /*
     * pre:  reservePrice = nil AND initPrice >= MIN_PRICE AND sd < ed
     * post: reservePrice = initPrice, currentBid = initPrice, status = OPEN,
     *       bids = [], log appended with "Auction Started"
     */
    public void startAuction(Double initPrice, String item, String sDate, String eDate) {

        LocalDate start = LocalDate.parse(sDate);
        LocalDate end   = LocalDate.parse(eDate);

        if (reservePrice != null)
            throw new IllegalStateException("Auction already started");

        if (!inPriceRange(initPrice))
            throw new IllegalArgumentException("Price below minimum of " + MIN_PRICE);

        if (!start.isBefore(end))
            throw new IllegalArgumentException("Start date must be before end date");

        reservePrice = initPrice;
        currentBid   = initPrice;
        bidItem      = item;
        startDate    = start;
        endDate      = end;
        bids         = new ArrayList<>();
        status       = Status.OPEN;
        log.add("Auction Started");

        invTest();
    }

    // ================= PLACE BID =================
    /*
     * pre:  status = OPEN, amount > currentBid,
     *       bidDate in [startDate, endDate]
     * post: bids = [mk_(name,amount)] ^ bids~,
     *       currentBid = amount, log appended with "Bid placed"
     */
    public void placeBid(Double amount, String date, String name) {

        if (status != Status.OPEN)
            throw new IllegalStateException("Auction is not open");

        if (reservePrice == null || currentBid == null)
            throw new IllegalStateException("Auction not properly initialised");

        LocalDate bidDate = LocalDate.parse(date);

        if (bidDate.isBefore(startDate) || bidDate.isAfter(endDate))
            throw new IllegalArgumentException("Bid date outside auction window");

        if (amount <= currentBid)
            throw new IllegalArgumentException(
                "Bid amount must exceed current bid of " + currentBid);

        // Prepend to keep descending order (hd bids = highest bid)
        bids.add(0, new Bid(amount, name, bidDate));
        currentBid  = amount;
        auctionDate = bidDate;
        log.add("Bid placed");

        invTest();
    }

    // ================= CLOSE AUCTION =================
    /*
     * pre:  status = OPEN, closeDate >= endDate, bids not empty
     * post: status = CLOSED, returns winner (hd bids) and winning amount,
     *       log appended with "Auction Closed"
     */
    public void closeAuction(String date) {

        LocalDate closeDate = LocalDate.parse(date);

        if (status != Status.OPEN)
            throw new IllegalStateException("Auction is not open");

        if (closeDate.isBefore(endDate))
            throw new IllegalStateException(
                "Cannot close before end date (" + endDate + ")");

        if (bids.isEmpty())
            throw new IllegalStateException("Cannot close auction with no bids");

        // hd bids is index 0 — highest bid (bids stored in descending order)
        Bid winner = bids.get(0);

        status = Status.CLOSED;
        log.add("Auction Closed");

        invTest();

        System.out.println("Auction Closed!");
        System.out.println("Winner: " + winner.bidder);
        System.out.println("Winning Bid: " + winner.amount);
    }

    // ================= CANCEL AUCTION =================
    /*
     * pre:  status = OPEN
     * post: status = CLOSED, log appended with "Auction Cancelled"
     */
    public void cancelAuction() {

        if (status != Status.OPEN)
            throw new IllegalStateException("Auction is not open");

        status = Status.CLOSED;
        log.add("Auction Cancelled");

        invTest();

        System.out.println("Auction cancelled successfully");
    }

    // ================= WITHDRAW BID =================
    /*
     * pre:  status = OPEN,
     *       exists b in elems bids such that b.bidder = name
     * post: bids = bids~ filtered to remove all entries for name,
     *       currentBid updated to new hd or reservePrice if empty,
     *       log appended with "Bid Withdrawn"
     */
    public void withdrawBid(String name) {

        if (status != Status.OPEN)
            throw new IllegalStateException("Auction is not open");

        boolean exists = bids.stream().anyMatch(b -> b.bidder.equals(name));
        if (!exists)
            throw new IllegalArgumentException("No bid found for bidder: " + name);

        bids.removeIf(b -> b.bidder.equals(name));

        // Update currentBid: hd bids if list non-empty, else reservePrice
        if (!bids.isEmpty()) {
            currentBid = bids.get(0).amount;
        } else {
            currentBid = reservePrice;
        }

        log.add("Bid Withdrawn");

        invTest();

        System.out.println("Bid withdrawn for: " + name);
        System.out.println("Current bid is now: " + currentBid);
    }

    // ================= GET HIGHEST BID =================
    /*
     * pre:  currentBid <> nil
     * post: amount = currentBid
     */
    public double getHighestBid() {

        if (currentBid == null)
            throw new IllegalStateException("No bid available — auction not started");

        return currentBid;
    }

    // ================= GET STATUS =================
    /*
     * post: s = status
     */
    public Status getStatus() {
        return status;
    }

    // ================= PRINT LOG =================
    public void printLog() {
        System.out.println("\n--- Auction Log ---");
        if (log.isEmpty()) {
            System.out.println("(empty)");
        } else {
            for (int i = 0; i < log.size(); i++) {
                System.out.println((i + 1) + ". " + log.get(i));
            }
        }
    }
}