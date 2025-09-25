package Util;

import java.text.NumberFormat;
import java.util.Locale;

public class MoedaUtil {

    public static String formatarMoeda(double valor) {
        return NumberFormat.getCurrencyInstance(Locale.forLanguageTag("pt-BR")).format(valor);
    }

}
