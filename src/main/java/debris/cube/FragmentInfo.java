package debris.cube;

import debris.TextUtil;

public enum FragmentInfo {
    R("fragment.resource"),
    S("fragment.struct"),
    L("fragment.life"),
    E("fragment.energy"),
    M("fragment.mind"),
    C("fragment.chaos")
    ;
    private final String key;

    FragmentInfo(String key) {
        this.key = key;
    }

    public String getTranslationKey() {
        return key;
    }
    public String getFragment() {
        return TextUtil.translate(key);
    }
}
