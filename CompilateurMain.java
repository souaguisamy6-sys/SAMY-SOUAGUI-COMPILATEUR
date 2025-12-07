package compilll;

import java.util.Scanner;
import java.util.ArrayList;

public class CompilateurMain {
    
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        
      
      
     
        
        while (true) {
            System.out.print("\n Entrer votre Code C : ");
            String code = sc.nextLine();
            
            if (code.equalsIgnoreCase("exit")) {
                
                break;
            }
            
            //  Analyse Lexicale
            System.out.println("\n  ANALYSE LEXICALE ");
            Analyseurlexical lex = new Analyseurlexical(code);
            ArrayList<String> tokensList = new ArrayList<>();
            
            String token;
            int tokenCount = 0;
            do {
                token = lex.prochainToken();
                if (!token.equals("#")) {
                    tokensList.add(token);
                    tokenCount++;
                    System.out.println("Token " + tokenCount + ": " + token);
                }
            } while (!token.equals("#"));
            
            //  Analyse Syntaxique
            System.out.println("\n ANALYSE SYNTAXIQUE ");
            System.out.print("Resultat : ");
            
            
            AnalyseurSyntaxique.analyser(tokensList.toArray(new String[tokensList.size()]));
            
            System.out.println("\n" + "=".repeat(60));
        }
        
        sc.close();
    }
}