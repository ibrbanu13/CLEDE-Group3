package test;

public class TestRunner {
    public static void main(String[] args) {

        // Member A — IDs, packages, vehicles, audit log
        TestUtil.suite("IDs", IdTests::run);
        TestUtil.suite("Package BST", PackageBSTTests::run);
        TestUtil.suite("Package AVL", PackageAVLTests::run);
        TestUtil.suite("Vehicle List", VehicleListTests::run);
        TestUtil.suite("Audit Log", AuditLogTests::run);
        TestUtil.suite("Package Loader", PackageLoaderTests::run);

        // Shared model tests
        TestUtil.suite("Request", RequestTests::run);
        TestUtil.suite("Vehicle", VehicleTests::run);

        // Member B — Queue, Heap, Graph, Dijkstra
        TestUtil.suite("Request Queue", RequestQueueTests::run);
        TestUtil.suite("Emergency Heap", EmergencyHeapTests::run);
        TestUtil.suite("Campus Graph", CampusGraphTests::run);
        TestUtil.suite("Dijkstra", DijkstraTests::run);
        TestUtil.suite("Route Result", RouteResultTests::run);

        // Member C — Registry, Dispatcher, Command Interface
        TestUtil.suite("Request Registry", RequestRegistryTests::run);
        TestUtil.suite("Dispatcher", DispatcherTests::run);
        TestUtil.suite("Command Interpreter", CommandInterpreterTests::run);

        // Final summary
        System.out.println();
        System.out.println("========== FINAL TEST SUMMARY ==========");
        System.out.println(TestUtil.passed + " passed, "
                + TestUtil.failed + " failed");

        System.exit(TestUtil.failed == 0 ? 0 : 1);
    }
}