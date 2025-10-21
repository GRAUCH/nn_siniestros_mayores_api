package com.velogica.batch.nnsiniestrosmayoresapi.translate;

import java.util.HashMap;

import com.velogica.batch.nnsiniestrosmayoresapi.translate.dto.Scale;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class NN2StAndSt2NN {

    static String CSAC300200 = "CSAC300200";
    static String SENSITIVE_LOST = "Pérdidas sensoriales y/o movilidad";
    static String BURNED = "Quemaduras";
    static String AMPUTATIONS = "Amputaciones";
    static String BROKEN_BONES = "Fracturas";
    static String SEVERE_TRAUMA = "Traumatismos Graves";
    static String NOT_INCLUDED = "Diagnosis not included in scale";

    HashMap<String, Scale> scales = new HashMap<String, Scale>();
    HashMap<String, String> refuseNN2St = new HashMap<String, String>();
    HashMap<String, String> refuseSt2NN = new HashMap<String, String>();

    public NN2StAndSt2NN() {
        loadScale();
        loadRefuseCodeNN2St();
        loadRefuseCodeSt2NN();
    }

    public String getClaimCause(String channel) {
        return "Request for a claim - " + channel;
    }

    public String getRefuseNN2StCode(String code) {
        String valret = null;
        if (refuseNN2St.containsKey(code)) {
            valret = refuseNN2St.get(code).split(";")[0];
        } else {
            log.error("The code " + code + " doesn't exist in NN refuse code");
        }
        return valret;
    }

    public String getRefuseNN2StDesc(String code) {
        String valret = null;
        if (refuseNN2St.containsKey(code)) {
            valret = refuseNN2St.get(code).split(";")[1];
        } else {
            log.error("The code " + code + " doesn't exist in NN refuse code");
        }
        return valret;
    }

    public String getRefuseSt2NNCode(String code) {
        String valret = null;
        if (refuseSt2NN.containsKey(code)) {
            valret = refuseSt2NN.get(code).split(";")[0];
        } else {
            log.error("The code " + code + " doesn't exist in ScorTelemed refuse code");
        }
        return valret;
    }

    public String getRefuseSt2NNDesc(String code) {
        String valret = null;
        if (refuseSt2NN.containsKey(code)) {
            valret = refuseSt2NN.get(code).split(";")[1];
        } else {
            log.error("The code " + code + " doesn't exist in ScorTelemed refuse code");
        }
        return valret;
    }

    public Scale getScale(String code) {
        Scale valret = null;
        if (scales.containsKey(code)) {
            valret = scales.get(code);
        } else {
            log.error("The code " + code + " doesn't exist in the scale table");
        }
        return valret;

    }

    private void loadRefuseCodeNN2St() {

        refuseNN2St.put("2", "54;No recibida documentación preliminar");
        refuseNN2St.put("8", "19;Exclusión");
        refuseNN2St.put("14", "13;Falta pago prima seguro");
        refuseNN2St.put("15", "20;Preexistencia");
        refuseNN2St.put("16", "18;Fecha siniestro posterior a declaración");
        refuseNN2St.put("27", "52;Abierto por error");
        refuseNN2St.put("28", "11;Periodo Carencia");
        refuseNN2St.put("29", "44;Garantía no contratada");
        refuseNN2St.put("31", "38;Por compañía");
        refuseNN2St.put("32", "17;Fecha siniestro anterior a suscripción");
        refuseNN2St.put("33", "30;No cumple requisitos");
        refuseNN2St.put("34", "16;Asegurado rechaza aportar pruebas");
        refuseNN2St.put("35", "22;Declaración fuera de plazo con alta médica");
        refuseNN2St.put("37", "15;Póliza no está en vigor");

    }

    private void loadRefuseCodeSt2NN() {

        refuseSt2NN.put("54", "2;Some of documents are not presented");
        refuseSt2NN.put("19", "8;Excluded risk");
        refuseSt2NN.put("13", "14;Not paid premiums");
        refuseSt2NN.put("20", "15;Old damage");
        refuseSt2NN.put("18", "16;Loss occurring beyond the validity period of the Polic");
        refuseSt2NN.put("52", "27;Object or cover selected wrongly");
        refuseSt2NN.put("11", "28;Event occur in Waiting period");
        refuseSt2NN.put("44", "29;Not insured cover");
        refuseSt2NN.put("38", "31;nsurance Company decision");
        refuseSt2NN.put("17", "32;Event occured before the validity period of the Policy");
        refuseSt2NN.put("30", "33;The claim does not fulfil requirements");
        refuseSt2NN.put("16", "34;Customer refuse to present evidence");
        refuseSt2NN.put("22", "35;Claim filing late and after medical discharge");
        refuseSt2NN.put("15", "37;Policy not in force");

    }

    private void loadScale() {
        scales.put("68", new Scale(CSAC300200, "RSSAC30020", SENSITIVE_LOST, "68",
                "Total and definitive loss of vision in one eye", 35000));
        scales.put("69", new Scale(CSAC300200, "RSSAC30020", SENSITIVE_LOST, "69",
                "Complete loss of the radial, ulnar, or median nerve", 25000));
        scales.put("70", new Scale(CSAC300200, "RSSAC30020", SENSITIVE_LOST, "70",
                "Fracture of the spine with spinal cord injury", 20000));
        scales.put("71", new Scale(CSAC300200, "RSSAC30020", SENSITIVE_LOST, "71",
                "Complete and definitive deafness of one ear", 20000));
        scales.put("123", new Scale(CSAC300200, "RSSAC30020", SENSITIVE_LOST, "123", NOT_INCLUDED, -1));

        scales.put("72", new Scale(CSAC300200, "RBSAC30020", BURNED, "72", "Third-degree burns ", 10000));
        scales.put("73", new Scale(CSAC300200, "RBSAC30020", BURNED, "73", "Second-degree burns", 4000));
        scales.put("123", new Scale(CSAC300200, "RBSAC30020", BURNED, "123", NOT_INCLUDED, -1));

        scales.put("74", new Scale(CSAC300200, "RASAC30020", AMPUTATIONS, "74", "Arm or hand  amputation ", 65000));
        scales.put("75", new Scale(CSAC300200, "RASAC30020", AMPUTATIONS, "75", "Leg amputation ", 60000));
        scales.put("76", new Scale(CSAC300200, "RASAC30020", AMPUTATIONS, "76", "Foot amputation ", 55000));
        scales.put("77",
                new Scale(CSAC300200, "RASAC30020", AMPUTATIONS, "77", "Four fingers of one hand amputation", 50000));
        scales.put("78", new Scale(CSAC300200, "RASAC30020", AMPUTATIONS, "78",
                "Partial amputation of a foot preserving the heel ", 20000));
        scales.put("79",
                new Scale(CSAC300200, "RASAC30020", AMPUTATIONS, "79", "Tthumb of the hand amputation", 20000));
        scales.put("80", new Scale(CSAC300200, "RASAC30020", AMPUTATIONS, "80",
                "Total amputation of an index finger or two phalanges thereof ", 15000));
        scales.put("81", new Scale(CSAC300200, "RASAC30020", AMPUTATIONS, "81", "A big toe amputation ", 10000));
        scales.put("82", new Scale(CSAC300200, "RASAC30020", AMPUTATIONS, "82",
                "Amputation of a toe (excluding big toe) ", 5000));
        scales.put("83", new Scale(CSAC300200, "RASAC30020", AMPUTATIONS, "83",
                "Total amputation of any other finger (no thumb or index finger) of a hand or two phalanges of the same ",
                5000));
        scales.put("123", new Scale(CSAC300200, "RASAC30020", AMPUTATIONS, "123", NOT_INCLUDED, -1));

        scales.put("84",
                new Scale(CSAC300200, "RFSAC30020", BROKEN_BONES, "84", "Fracture with knee dislocation ", 20000));
        scales.put("85",
                new Scale(CSAC300200, "RFSAC30020", BROKEN_BONES, "85", "Fracture with hip dislocation  ", 15000));
        scales.put("86", new Scale(CSAC300200, "RFSAC30020", BROKEN_BONES, "86", "Diaphragmatic rupture ", 10000));
        scales.put("87",
                new Scale(CSAC300200, "RFSAC30020", BROKEN_BONES, "87", "Skull fracture without bleeding", 5000));
        scales.put("88",
                new Scale(CSAC300200, "RFSAC30020", BROKEN_BONES, "88", "Skull fracture with hemorrhage", 15000));
        scales.put("89", new Scale(CSAC300200, "RFSAC30020", BROKEN_BONES, "89",
                "Fracture without dislocation of the neck of the femur, cotyl, trocanters ", 6000));
        scales.put("90", new Scale(CSAC300200, "RFSAC30020", BROKEN_BONES, "90",
                "Fracture of the spine without neurological injury excluding sacrum and coccyx ", 6000));
        scales.put("91", new Scale(CSAC300200, "RFSAC30020", BROKEN_BONES, "91", "Pelvic fracture ", 6000));
        scales.put("92", new Scale(CSAC300200, "RFSAC30020", BROKEN_BONES, "92",
                "Fracture of the diaphysis of the femur ", 5500));
        scales.put("93", new Scale(CSAC300200, "RFSAC30020", BROKEN_BONES, "93", "Trimaleolar fracture ", 5000));
        scales.put("94",
                new Scale(CSAC300200, "RFSAC30020", BROKEN_BONES, "94", "Fracture of the sacrum and/or coccyx ", 4000));
        scales.put("95", new Scale(CSAC300200, "RFSAC30020", BROKEN_BONES, "95", "Fracture of femur condyles ", 3000));
        scales.put("96",
                new Scale(CSAC300200, "RFSAC30020", BROKEN_BONES, "96", "Fracture of tibia and/or fibula ", 3000));
        scales.put("97", new Scale(CSAC300200, "RFSAC30020", BROKEN_BONES, "97", "Radius and/or ulna fracture ", 3000));
        scales.put("98", new Scale(CSAC300200, "RFSAC30020", BROKEN_BONES, "98", "Calcaneal fracture ", 3000));
        scales.put("100", new Scale(CSAC300200, "RFSAC30020", BROKEN_BONES, "100", "Humerus fracture ", 3000));
        scales.put("101",
                new Scale(CSAC300200, "RFSAC30020", BROKEN_BONES, "101", "Unimaleolar ankle fracture ", 3000));
        scales.put("102", new Scale(CSAC300200, "RFSAC30020", BROKEN_BONES, "102", "Patella fracture ", 3000));
        scales.put("103",
                new Scale(CSAC300200, "RFSAC30020", BROKEN_BONES, "103", "Tarsal or metatarsal fracture ", 2500));
        scales.put("104", new Scale(CSAC300200, "RFSAC30020", BROKEN_BONES, "104", "Carpal or wrist fracture ", 2000));
        scales.put("105", new Scale(CSAC300200, "RFSAC30020", BROKEN_BONES, "105",
                "Fracture of the scapula or shoulder blade ", 2000));
        scales.put("106", new Scale(CSAC300200, "RFSAC30020", BROKEN_BONES, "106", "Clavicle fracture ", 2000));
        scales.put("108", new Scale(CSAC300200, "RFSAC30020", BROKEN_BONES, "108", "Lower jaw fracture ", 2000));
        scales.put("109", new Scale(CSAC300200, "RFSAC30020", BROKEN_BONES, "109",
                "Rib or sternum fracture with or without organic involvement ", 1500));
        scales.put("110", new Scale(CSAC300200, "RFSAC30020", BROKEN_BONES, "110",
                "Fracture of the phalanges or fingers of the hand ", 1000));
        scales.put("111", new Scale(CSAC300200, "RFSAC30020", BROKEN_BONES, "111", "Metacarpal fracture  ", 1000));
        scales.put("112",
                new Scale(CSAC300200, "RFSAC30020", BROKEN_BONES, "112", "Fracture of the toe or phalanges ", 1000));
        scales.put("113", new Scale(CSAC300200, "RFSAC30020", BROKEN_BONES, "113",
                "Fracture of facial bones (excluding lower jaw) ", 1000));
        scales.put("114", new Scale(CSAC300200, "RFSAC30020", BROKEN_BONES, "114",
                "Fracture of the fisis of the deferred pubis", 12000));
        scales.put("123", new Scale(CSAC300200, "RFSAC30020", BROKEN_BONES, "123", NOT_INCLUDED, -1));

        scales.put("116", new Scale(CSAC300200, "RTSAC30020", SEVERE_TRAUMA, "116",
                "Multiple severe trauma with hospital admission of more than 30 days ", 6000));
        scales.put("117", new Scale(CSAC300200, "RTSAC30020", SEVERE_TRAUMA, "117",
                "Traumatic neumotorax and/or traumatic hemotorax ", 2500));
        scales.put("121", new Scale(CSAC300200, "RTSAC30020", SEVERE_TRAUMA, "121",
                "Cerebral hemorrhage from traumatic brain injury without fracture ", 2500));
        scales.put("122", new Scale(CSAC300200, "RTSAC30020", SEVERE_TRAUMA, "122",
                "Open and ulcerated lesions in the eye ", 2000));
        scales.put("123", new Scale(CSAC300200, "RTSAC30020", SEVERE_TRAUMA, "123", NOT_INCLUDED, -1));

    }
}
