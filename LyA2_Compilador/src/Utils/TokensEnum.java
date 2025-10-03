package Utils;

public enum TokensEnum {
    // ----------------------------------------------------
    // PALABRAS CLAVE (Keywords)
    // ----------------------------------------------------
    CL(1, "class"),
    TM(2, "void"),
    PRIF(3, "if"),
    PRE(4, "else"),
    PRSW(5, "switch"),
    PRW(6, "while"),
    PRDO(7, "do"),
    RTN(8, "return"),
    ASR(9, "assert"),
    CS(10, "case"),
    BR(11, "break"),
    DF(12, "default"),
    NU(13, "null"),
    RF(14, "this"),
    PRF(15, "for"),
    MA(20, "public|protected|private|abstract"),
    SY(21, "synchronized"),
    PCK(22, "package"),
    EXTS(23, "extends"),
    FIN(24, "finally"),
    NW(25, "new"),
    IMPL(26, "implements"),
    ISE(27, "try"),
    IMP(28, "import"),
    TH(29, "throws"),
    INOF(30, "instanceof"),
    TDD(31, "final"),
    ST(32, "static"),
    SPR(33, "super"),
    TD(40, "int|boolean|double|float|long|short|byte|char"),
    STR(41, "String"),
    SYST(45, "System"),
    PROUT(46, "out"),
    PRIN(47, "in"),  // ⚠️ Quité el guion bajo del grupo con nombre
    PRINT(48, "print"),
    PRINTLN(49, "println"),

    // ----------------------------------------------------
    // OPERADORES Y SÍMBOLOS
    // ----------------------------------------------------
    DOP(50, ":"),
    OPT(51, "\\?"),
    ODA(52, "="),
    OPA(53, "/|\\*|\\+|\\-|%"),
    DEC(54, "--"),
    INC(55, "\\+\\+"),
    OPR(56, "<|>|==|<=|>=|!="),
    OPL(57, "\\|\\||&&|\\||&|!"), 

    // DELIMITADORES
    FI(60, ";"),
    LLA(61, "\\{"),
    LLC(62, "\\}"),
    PA(63, "\\("),
    PC(64, "\\)"),
    COA(65, "\\["),
    COC(66, "\\]"),
    CA(67, "\\."),
    CO(68, ","),

    // ----------------------------------------------------
    // VALORES Y LITERALES
    // ----------------------------------------------------
    VTB(100, "\"false\"|\"true\""),
    VTE(101, "\\d+"),
    VTF(102, "\\d*\\.\\d+"),
    VTC(103, "'(\\\\.|[^\\\\'])'"), 
    VTS(104, "\"([^\\\\\"]|\\\\.)*\""), 
    ID(105, "[a-zA-Z_]\\w*"),

    // ----------------------------------------------------
    // COMENTARIOS Y ERRORES
    // ----------------------------------------------------
    CBL(200, "/\\*[\\s\\S]*?\\*/"),
    CLN(201, "//.*"),
    ERROR_ID(300, "\\d\\w*"),
    ERROR_UNEX(301, "[^\\s\\w{}\\[\\]();=+\\-*/%&|!<>?:\",.]+");

    private final int codigo;
    private final String regex;

    TokensEnum(int codigo, String regex) {
        this.codigo = codigo;
        this.regex = regex;
    }

    public int getCodigo() {
        return codigo;
    }

    public String getRegex() {
        return regex;
    }
}
