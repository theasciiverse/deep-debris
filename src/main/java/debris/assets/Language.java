package debris.assets;

import java.util.ResourceBundle;

public enum Language {
    EN_GB(ResourceBundle.getBundle("debris/assets/lang/locale_en")),
    FI_FI(ResourceBundle.getBundle("debris/assets/lang/locale_fi"));
    public final ResourceBundle bundle;

    Language(ResourceBundle path) {this.bundle = path;}
}
