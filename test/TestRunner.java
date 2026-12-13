package test;

public class TestRunner {
    public static void main(String[] args) {
        
        TestUtil.suite("IDs", IdTests::run);
        TestUtil.suite("PackageBST", PackageBSTTests::run);
        TestUtil.suite("PackageAVL", PackageAVLTests::run);
        TestUtil.suite("VehicleList", VehicleListTests::run);
        TestUtil.suite("AuditLog", AuditLogTests::run);
        TestUtil.suite("PackageLoader", PackageLoaderTests::run);

        TestUtil.suite("Queue, Heap, Campus Graph, Dijkstra", MemberBTests::run);
        
        System.out.println();
        System.out.println(TestUtil.passed + " passed, " + TestUtil.failed + " failed");
        System.exit(TestUtil.failed == 0 ? 0 : 1);
    }
}