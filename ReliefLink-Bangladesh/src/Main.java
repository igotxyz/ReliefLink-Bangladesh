import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Entry point for ReliefLink Bangladesh — Bangladesh Disaster Relief Request &
 * Distribution Management System (BIC2214 Data Structures & Algorithms Project).
 */
public class Main {
    public static void main(String[] args) {
        int port = ReliefManagementServer.DEFAULT_PORT;
        if (args.length > 0) {
            try {
                port = Integer.parseInt(args[0]);
            } catch (NumberFormatException ignored) {
                port = ReliefManagementServer.DEFAULT_PORT;
            }
        }

        String dataDir = resolvePath("data");
        String publicDir = resolvePath("public");

        try {
            ReliefManagementService service = new ReliefManagementService(dataDir);
            service.initialize();

            int corrupt = service.getLastCorruptRecordCount();
            if (corrupt > 0) {
                System.out.println("[Warning] Skipped " + corrupt + " malformed record(s) while restoring data.");
            }

            ReliefManagementServer server = new ReliefManagementServer(service, publicDir);
            server.start(port);

            System.out.println("==========================================================");
            System.out.println("  RELIEFLINK BANGLADESH");
            System.out.println("  Academic DSA Simulation (BIC2214)");
            System.out.println("  Server running at: http://127.0.0.1:" + port);
            System.out.println("  Local alias URL:   http://localhost:" + port);
            System.out.println("  Data directory:    " + Paths.get(dataDir).toAbsolutePath());
            System.out.println("  Press Ctrl+C to stop the server.");
            System.out.println("==========================================================");
        } catch (Exception ex) {
            System.err.println("Failed to start ReliefLink Bangladesh server: " + ex.getMessage());
            ex.printStackTrace();
            System.exit(1);
        }
    }

    private static String resolvePath(String folderName) {
        Path direct = Paths.get(folderName);
        if (Files.exists(direct)) {
            return direct.toString();
        }
        Path nested = Paths.get("ReliefLink-Bangladesh", folderName);
        if (Files.exists(nested)) {
            return nested.toString();
        }
        return direct.toString();
    }
}
