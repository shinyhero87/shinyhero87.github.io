/**
 * Warehouse.java
 * 
 * Author: [Your Name]
 * Description: Implements the Warehouse class for CS 143 Assignment 1-1 using arrays instead of HashMap.
 */

 public class Warehouse {

    private int size;
    private int limitPerItem;
    private int[] itemCodes;
    private int[] itemCounts;
    private int currentCapacity;

    // Constructor
    public Warehouse(int size, int limitPerItem) {
        this.size = size;
        this.limitPerItem = limitPerItem;
        this.itemCodes = new int[size]; // Stores item codes
        this.itemCounts = new int[size]; // Stores counts for respective item codes
        this.currentCapacity = 0;
    }

    // Get the maximum capacity of the warehouse
    public int getSize() {
        return size;
    }

    // Get the maximum limit per item
    public int getLimitPerItem() {
        return limitPerItem;
    }

    // Receive a truckload of items
    public int receive(int itemCode, int itemCount) {
        int canLoad = 0;

        for (int i = 0; i < size; i++) {
            // If the item is already stored, add to it
            if (itemCodes[i] == itemCode || itemCounts[i] == 0) {
                int currentItemCount = itemCounts[i];
                int availableItemSpace = limitPerItem - currentItemCount;
                int availableWarehouseSpace = size - currentCapacity;

                canLoad = Math.min(itemCount, Math.min(availableItemSpace, availableWarehouseSpace));

                // Update storage
                if (canLoad > 0) {
                    if (itemCounts[i] == 0) {
                        itemCodes[i] = itemCode;
                    }
                    itemCounts[i] += canLoad;
                    currentCapacity += canLoad;
                }

                break;
            }
        }

        // Return the number of pallets left on the truck
        return itemCount - canLoad;
    }

    // Ship items from the warehouse
    public int ship(int itemCode, int itemCount) {
        int canShip = 0;

        for (int i = 0; i < size; i++) {
            if (itemCodes[i] == itemCode) {
                int currentItemCount = itemCounts[i];

                canShip = Math.min(itemCount, currentItemCount);

                // Update storage
                if (canShip > 0) {
                    itemCounts[i] -= canShip;
                    currentCapacity -= canShip;

                    // Reset the slot if count reaches zero
                    if (itemCounts[i] == 0) {
                        itemCodes[i] = 0;
                    }
                }

                break;
            }
        }

        // Return the number of pallets shipped
        return canShip;
    }
}
