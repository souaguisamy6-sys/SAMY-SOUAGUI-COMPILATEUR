package compilll;

public class Analyseurlexical {
    private String x;
    private int y;
    private char c;
    
    public Analyseurlexical(String code) {
        this.x = code + "#";
        this.y = 0;
        this.c = this.x.charAt(0);
    }
    
    // Automate des nombres
    private final int[][] autnmbr = {
        {1, 2, -1, -1},
        {1, 3, 4, -1},
        {-1, -1, -1, -1},
        {3, -1, 4, -1},
        {4, 4, 4, 4}
    };
    
    // Automate des identifiants
    private final int[][] autident = {
        {1, -1, 1, -1, -1},
        {1, 1, 1, 2, -1}
    };
    
    // Automate des opérateurs généraux
    private final int[][] autoper = {
        {1, -1, -1},
        {2, 3, -1},
        {3, 3, -1},
        {3, 3, 3}
    };
    
    // NOUVEAU : Automate pour ++ (incrémentation)
    private final int[][] autInc = {
        {1, -1, -1},  // État 0 : attend '+'
        {2, -1, -1},  // État 1 : a vu un '+', attend un autre '+'
        {3, 3, 3}     // État 2 : a vu "++", état final
    };
    
    // NOUVEAU : Automate pour -- (décrémentation)
    private final int[][] autDec = {
        {1, -1, -1},  // État 0 : attend '-'
        {2, -1, -1},  // État 1 : a vu un '-', attend un autre '-'
        {3, 3, 3}     // État 2 : a vu "--", état final
    };
    
    // Méthodes de reconnaissance
    private boolean estChiffre(char a) { return a >= '0' && a <= '9'; }
    private boolean estLettre(char a) { return (a >= 'a' && a <= 'z') || (a >= 'A' && a <= 'Z'); }
    private boolean estSouligne(char a) { return a == '_'; }
    private boolean estPoint(char a) { return a == '.'; }
    private boolean estEspace(char a) { return a == ' ' || a == '\t' || a == '\n' || a == '\r'; }
    
    private boolean estSeparateur(char a) {
        char[] sep = {'{','}','(',')','[',']',';',','};
        for (char s : sep) if (s == a) return true;
        return false;
    }
    
    private boolean estOperateur(char a) {
        char[] ops = {'+','-','*','/','=','<','>','!','&','|','%'};
        for (char o : ops) if (o == a) return true;
        return false;
    }
    
    private boolean estInconnu(char a) {
        return !estChiffre(a) && !estLettre(a) && !estSouligne(a)
                && !estPoint(a) && !estEspace(a) && !estSeparateur(a)
                && !estOperateur(a) && a != '#' && a != '"' && a != '\'';
    }
    
    // Colonnes pour les automates
    private int colonneNombre(char a) {
        if (estChiffre(a)) return 0;
        if (estPoint(a)) return 1;
        if (estInconnu(a)) return 3;
        return 2;
    }
    
    private int colonneIdent(char a) {
        if (estLettre(a)) return 0;
        if (estChiffre(a)) return 1;
        if (estSouligne(a)) return 2;
        if (estInconnu(a)) return 4;
        return 3;
    }
    
    private int colonneOper(char a) {
        if (estOperateur(a)) return 0;
        if (estInconnu(a)) return 2;
        return 1;
    }
    
    // NOUVEAU : Colonnes pour l'automate ++
    private int colonneInc(char a) {
        if (a == '+') return 0;      // C'est un '+'
        if (estInconnu(a)) return 2; // Caractère inconnu
        return 1;                    // Autre caractère
    }
    
    // NOUVEAU : Colonnes pour l'automate --
    private int colonneDec(char a) {
        if (a == '-') return 0;      // C'est un '-'
        if (estInconnu(a)) return 2; // Caractère inconnu
        return 1;                    // Autre caractère
    }
    
    // Méthode pour avancer
    private void suivant() {
        y++;
        if (y < x.length()) {
            c = x.charAt(y);
        }
    }
    
    // Méthode pour vérifier fin
    private boolean estFin() {
        return y >= x.length() || c == '#';
    }
    
    public String prochainToken() {
        // Passer les espaces
        while (!estFin() && estEspace(c)) {
            suivant();
        }
        
        if (estFin()) {
            return "#";
        }
        
        // NOUVEAU : Vérifier d'abord ++ et --
        if (c == '+') {
            // Essayer de reconnaître ++
            String resultat = analyserIncrementation();
            if (!resultat.isEmpty()) {
                return resultat;
            }
        }
        
        if (c == '-') {
            // Essayer de reconnaître --
            String resultat = analyserDecrementation();
            if (!resultat.isEmpty()) {
                return resultat;
            }
        }
        
        // Analyser selon le type
        if (estChiffre(c)) return analyserNombre();
        if (estLettre(c) || estSouligne(c)) return analyserIdent();
        if (estOperateur(c)) return analyserOperateur();
        if (estSeparateur(c)) return analyserSeparateur();
        
        // Erreur
        char err = c;
        suivant();
        return "<erreur -----> " + err + ">";
    }
    
    private String analyserNombre() {
        int etat = 0;
        String valeur = "";
        
        while (!estFin() && etat != -1 && etat != 4) {
            int col = colonneNombre(c);
            etat = autnmbr[etat][col];
            
            if (etat != -1 && etat != 4) {
                valeur += c;
                suivant();
            }
        }
        
        if (etat == 4) {
            return "<nombre -----> " + valeur + ">";
        }
        return "<erreur -----> " + valeur + ">";
    }
    
    private String analyserIdent() {
        int etat = 0;
        String valeur = "";
        
        while (!estFin() && etat != -1 && etat != 2) {
            int col = colonneIdent(c);
            etat = autident[etat][col];
            
            if (etat != -1 && etat != 2) {
                valeur += c;
                suivant();
            }
        }
        
        if (etat == 2 || (!valeur.isEmpty() && !estLettre(c) && !estChiffre(c) && !estSouligne(c))) {
            // Vérifier mots-clés
            if (estMotCle(valeur)) {
                return "<motcle -----> " + valeur + ">";
            }
            return "<identificateur -----> " + valeur + ">";
        }
        
        return "<erreur -----> " + valeur + ">";
    }
    
    private String analyserOperateur() {
        int etat = 0;
        String valeur = "";
        
        while (!estFin() && etat != -1 && etat != 3) {
            int col = colonneOper(c);
            etat = autoper[etat][col];
            
            if (etat != -1 && etat != 3) {
                valeur += c;
                suivant();
            }
        }
        
        if (etat == 2 || etat == 3) {
            return "<operateur -----> " + valeur + ">";
        }
        return "<erreur -----> " + valeur + ">";
    }
    
    // NOUVEAU : Analyseur d'incrémentation ++
    private String analyserIncrementation() {
        int etat = 0;
        String valeur = "";
        
        while (!estFin() && etat != -1 && etat != 2) {
            int col = colonneInc(c);
            etat = autInc[etat][col];
            
            if (etat != -1 && etat != 2) {
                valeur += c;
                suivant();
            }
        }
        
        if (etat == 2) {
            return "<operateur -----> " + valeur + ">";
        }
        return "";
    }
    
    // NOUVEAU : Analyseur de décrémentation --
    private String analyserDecrementation() {
        int etat = 0;
        String valeur = "";
        
        while (!estFin() && etat != -1 && etat != 2) {
            int col = colonneDec(c);
            etat = autDec[etat][col];
            
            if (etat != -1 && etat != 2) {
                valeur += c;
                suivant();
            }
        }
        
        if (etat == 2) {
            return "<operateur -----> " + valeur + ">";
        }
        return "";
    }
    
    private String analyserSeparateur() {
        char sep = c;
        suivant();
        return "<separateur -----> " + sep + ">";
    }
    
    private boolean estMotCle(String t) {
        return t.equals("if") || t.equals("else") || t.equals("while") || 
               t.equals("for") || t.equals("int") || t.equals("char") ||
               t.equals("return") || t.equals("void");
    }
}