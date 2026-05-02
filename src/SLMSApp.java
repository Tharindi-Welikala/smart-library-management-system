import cli.CLI;
import service.LibraryService;

public class SLMSApp {
    
    public static void main(String[] args) {
        LibraryService lib = new LibraryService();
        CLI cli = new CLI(lib);
        cli.run();
    }
}