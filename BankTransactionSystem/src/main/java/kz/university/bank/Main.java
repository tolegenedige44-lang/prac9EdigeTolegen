package kz.university.bank;

public class Main {

    public static void main(String[] args) {

        AccountService service =
                new AccountService("jdbc:sqlite:bank.db");

        service.createTable();

        System.out.println("BEFORE TRANSFER:");
        service.showAccounts();

        TransactionResult result =
                service.transferMoney(1, 2, 3000);

        System.out.println("\nRESULT:");
        System.out.println(result);

        System.out.println("\nAFTER TRANSFER:");
        service.showAccounts();
    }
}
