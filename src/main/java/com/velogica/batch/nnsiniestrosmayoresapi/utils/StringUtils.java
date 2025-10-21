package com.velogica.batch.nnsiniestrosmayoresapi.utils;

import java.text.NumberFormat;
import java.util.Locale;
import java.util.StringTokenizer;

/**
 * The Class NumberUtils.
 */
public class StringUtils {

	
	/**
	 * Convert to string decimal.
	 *
	 * @param valor the valor
	 * @return the string
	 */
	public String convertToStringDecimal(Double valor) {
		Locale l = Locale.getDefault(); 

	    NumberFormat formatter = NumberFormat.getNumberInstance(l);
	    formatter.setMaximumFractionDigits(2);

	    return formatter.format(valor);
	}

	/**
	 * CAMPO TIENE INFORMACION.
	 *
	 * @param campo the campo
	 * @return true, if successful
	 */
	public boolean campoContieneInformacion(String campo) {
		return campo != null && !campo.isEmpty() && !campo.equals("00000000");
	}

	/**
	 * DEVUELVE TEXTO INTERLINEADO.
	 *
	 * @param cadenaTexto the cadena texto
	 * @return the string
	 */
	public String devolverTextoInterlineado(String[] cadenaTexto) {
		StringBuffer entrada = new StringBuffer();
		StringBuffer salida = new StringBuffer();
		for (int i = 0; i < cadenaTexto.length; i++) {
			if (campoContieneInformacion(cadenaTexto[i])) {
				entrada.append(cadenaTexto[i] + "#");
			}
		}
		StringTokenizer tokenizer = new StringTokenizer(entrada.toString(), "#");
		while (tokenizer.hasMoreElements()) {
			salida.append(tokenizer.nextElement() + "\n");
		}

		return salida.toString();
	}



}
