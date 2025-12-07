package compilll;

import java.util.ArrayList;

public class AnalyseurSyntaxique {
    
    static ArrayList<String> tokens;
    static int i = 0;
    static boolean erreur = false;  // Ajout d'un flag d'erreur
    
    static String TC() {
        if (i < tokens.size()) {
            return tokens.get(i);
        }
        return "#";
    }
    
    public static void analyser(String[] tokensArray) {
        tokens = new ArrayList<>();
        for (String token : tokensArray) {
            tokens.add(token);
        }
        
        i = 0; 
        erreur = false;  // Initialiser erreur
        Z();    
    }
    
    static void Z() {
        S();
        if (!TC().equals("#")) {
            System.out.println("faux");
        } else {
            System.out.println("juste");
        }
    }
    
    static void S() {
        if (estMotCle("if")) {
            if_stmt();
        } else {
            autre_stmt();
        }
    }
    
    static void if_stmt() {
        // IF
        if (estMotCle("if")) {
            i++;
        } else {
            System.out.println("Erreur: 'if' attendu");
            erreur = true;
            return;
        }
        
        // '('
        if (estSeparateur("(")) {
            i++;
        } else {
            System.out.println("Erreur: '(' attendu");
            erreur = true;
            return;
        }
        
        // condition
        condition();
        if (erreur) return;
        
        // ')'
        if (estSeparateur(")")) {
            i++;
        } else {
            System.out.println("Erreur: ')' attendu");
            erreur = true;
            return;
        }
        
        // instruction (peut être simple ou bloc)
        instruction();
        if (erreur) return;
        
        // [ELSE instruction]
        if (estMotCle("else")) {
            i++;
            instruction();
        }
    }
    
    static void condition() {
        expression();
        if (erreur) return;
        
        if (estOperateurRelationnel()) {
            i++;
            expression();
        }
    }
    
    static boolean estOperateurRelationnel() {
        String valeur = extraireValeur(TC());
        return valeur.equals(">") || valeur.equals("<") || 
               valeur.equals(">=") || valeur.equals("<=") ||
               valeur.equals("==") || valeur.equals("!=");
    }
    
    static void expression() {
        terme();
        if (erreur) return;
        
        while (estOperateurAdditif()) {
            i++;
            terme();
            if (erreur) return;
        }
    }
    
    static boolean estOperateurAdditif() {
        String valeur = extraireValeur(TC());
        return valeur.equals("+") || valeur.equals("-");
    }
    
    static void terme() {
        facteur();
        if (erreur) return;
        
        while (estOperateurMultiplicatif()) {
            i++;
            facteur();
            if (erreur) return;
        }
    }
    
    static boolean estOperateurMultiplicatif() {
        String valeur = extraireValeur(TC());
        return valeur.equals("*") || valeur.equals("/") || valeur.equals("%");
    }
    
    static void facteur() {
        if (estIdentificateur() || estNombre()) {
            i++;
        } else if (estSeparateur("(")) {
            i++;
            expression();
            if (erreur) return;
            
            if (estSeparateur(")")) {
                i++;
            } else {
                System.out.println("Erreur: ')' attendu");
                erreur = true;
            }
        } else {
            System.out.println("Erreur facteur: " + TC());
            erreur = true;
        }
    }
    
    // CORRECTION ICI : instruction peut être if_stmt, affectation, ;, ou bloc
    static void instruction() {
        if (estMotCle("if")) {
            if_stmt();
        } else if (estSeparateur(";")) {
            i++;  // Instruction vide
        } else if (estIdentificateur()) {
            affectation();
        } else if (estSeparateur("{")) {
            bloc();
        } else {
            System.out.println("Erreur instruction: " + TC());
            erreur = true;
        }
    }
    
    static void autre_stmt() {
        if (estSeparateur(";")) {
            i++;
        } else if (estIdentificateur()) {
            affectation();
        } else if (estSeparateur("{")) {
            bloc();
        } else {
            System.out.println("Erreur autre_stmt: " + TC());
            erreur = true;
        }
    }
    
    static void affectation() {
        // ident
        i++;
        
        // '='
        if (estOperateur("=")) {
            i++;
        } else {
            System.out.println("Erreur: '=' attendu");
            erreur = true;
            return;
        }
        
        // expression
        expression();
        if (erreur) return;
        
        // ';'
        if (estSeparateur(";")) {
            i++;
        } else {
            System.out.println("Erreur: ';' attendu");
            erreur = true;
        }
    }
    
    static void bloc() {
        // '{'
        i++;
        
        // {instruction}
        while (!estSeparateur("}") && !TC().equals("#") && !erreur) {
            instruction();
        }
        
        if (erreur) return;
        
        // '}'
        if (estSeparateur("}")) {
            i++;
        } else {
            System.out.println("Erreur: '}' attendu");
            erreur = true;
        }
    }
    
    static String extraireValeur(String token) {
        if (token.contains("----->")) {
            int start = token.indexOf("----->") + 7;
            int end = token.lastIndexOf(">");
            if (start < end && start < token.length() && end <= token.length()) {
                return token.substring(start, end).trim();
            }
        }
        return "";
    }
    
    static boolean estMotCle(String mot) {
        return TC().contains("<motcle -----> " + mot + ">") ||
               TC().contains("<motclespecial -----> " + mot + ">");
    }
    
    static boolean estSeparateur(String sep) {
        return TC().contains("<separateur -----> " + sep + ">");
    }
    
    static boolean estOperateur(String op) {
        String valeur = extraireValeur(TC());
        return valeur.equals(op);
    }
    
    static boolean estIdentificateur() {
        return TC().contains("<identificateur");
    }
    
    static boolean estNombre() {
        return TC().contains("<nombre");
    }
}