package com.velogica.batch.nnsiniestrosmayoresapi.utils;

import java.lang.reflect.Type;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

import org.apache.commons.lang3.StringUtils;

import com.google.gson.ExclusionStrategy;
import com.google.gson.FieldAttributes;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonSerializer;
import com.google.gson.reflect.TypeToken;

public class GSONConverted {

    private GSONConverted() {
        // To fix sonar error
    }

    /**
     * To JSON string.
     *
     * @param jsonObj the json obj
     * @return the string
     */
    // public static String toJSONString(Expediente jsonObj, String dateFormat) {
    //     Gson gson = new GsonBuilder().setPrettyPrinting().serializeNulls().setExclusionStrategies(attributesExclused())
    //             .registerTypeAdapter(LocalDate.class,
    //                     (JsonSerializer<LocalDate>) (localDate, type, context) -> new JsonPrimitive(
    //                             localDate.format(DateTimeFormatter.ofPattern(dateFormat))))
    //             .registerTypeAdapter(LocalDate.class, (JsonDeserializer<LocalDate>) (jsonElement, type,
    //                     context) -> LocalDate.parse(jsonElement.getAsString(), DateTimeFormatter.ofPattern(dateFormat)))
    //             .create();

    //     return gson.toJson(jsonObj);

    // }

    public static <T> String toJSONString(T jsonObj, Class<T> classOfT, String dateFormat) {
        Gson gson = new GsonBuilder().setPrettyPrinting().serializeNulls().setExclusionStrategies(attributesExclused())
                .registerTypeAdapter(LocalDate.class,
                        (JsonSerializer<LocalDate>) (localDate, type, context) -> new JsonPrimitive(
                                localDate.format(DateTimeFormatter.ofPattern(dateFormat))))
                .registerTypeAdapter(LocalDate.class, (JsonDeserializer<LocalDate>) (jsonElement, type,
                        context) -> LocalDate.parse(jsonElement.getAsString(), DateTimeFormatter.ofPattern(dateFormat)))
                .create();

        return gson.toJson(jsonObj,classOfT);

    }


    /**
     * To transform the json input to a object or list object of the sended class by
     * parameter.
     *
     * @param <T>        The generic type
     * @param json       Input data in JSON format
     * @param rawType    Type of the class to which it want transform the input json
     * @param isBodyList To know if json input contain a list
     * 
     * @return Returns The object of the class clazz with all the data from the json
     *         input.
     */
    public static <T> T fromJson(String json, Type rawType, boolean isBodyList, String dateFormat) {
        T result = null;
        if (json != null && !json.isEmpty()) {
            json = StringUtils.remove(json, "\\r\\n");

            Type listType;

            if (isBodyList) {
                listType = TypeToken.getParameterized(List.class,rawType)
                		.getType();
            } else {
                listType = TypeToken.getParameterized(rawType).getType();
            }

            Gson gson = new GsonBuilder().setPrettyPrinting().serializeNulls()
                    .setExclusionStrategies(attributesExclused())
                    .registerTypeAdapter(LocalDate.class,
                            (JsonSerializer<LocalDate>) (localDate, type, context) -> new JsonPrimitive(
                                    localDate.format(DateTimeFormatter.ofPattern(dateFormat))))
                    .registerTypeAdapter(LocalDate.class,
                            (JsonDeserializer<LocalDate>) (jsonElement, type, context) -> LocalDate
                                    .parse(jsonElement.getAsString(), DateTimeFormatter.ofPattern(dateFormat)))
                    .create();

            result = gson.fromJson(json, listType);

        }
        return result;
    }

    /**
     * To exclude Attributes.
     *
     * @return the exclusion strategy
     */
    private static ExclusionStrategy attributesExclused() {
        return new ExclusionStrategy() {
            @Override
            public boolean shouldSkipField(FieldAttributes field) {
                boolean ret = false;
                if (field.getName().equals("__equalsCalc")) {
                    ret = true;
                }
                if (field.getName().equals("__hashCodeCalc")) {
                    ret = true;
                }

                return ret;
            }

            @Override
            public boolean shouldSkipClass(Class<?> clazz) {
                return false;
            }
        };
    }
}
