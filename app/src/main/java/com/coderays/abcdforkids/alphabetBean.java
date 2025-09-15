package com.coderays.abcdforkids;



import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;


public class alphabetBean {


    private static ArrayList<HashMap<String, String>> sightWordsArrayList;

    private static ArrayList<HashMap<String, String>> alphabetGameArrayList;
    private static ArrayList<HashMap<String, String>> vehiclesGameArrayList;
    private static ArrayList<HashMap<String, String>> animalsGameArrayList;
    private static ArrayList<HashMap<String, String>> colorsGameArrayList;
    private static ArrayList<HashMap<String, String>> shapesGameArrayList;
    private static ArrayList<HashMap<String, String>> fruitsGameArrayList;
    private static ArrayList<HashMap<String, String>> numbersGameArrayList;
    private static ArrayList<HashMap<String, String>> vegetablesGameArrayList;
    private static ArrayList<HashMap<String, String>> birdsGameArrayList;

    private static ArrayList<HashMap<String, String>> bodyPartsArrayList;
    private static ArrayList<HashMap<String, String>> solarSystemArrayList;

    private static ArrayList<HashMap<String, String>> factsArrayList;
    private static ArrayList<HashMap<String, String>> habitsArrayList;

    private static ArrayList<HashMap<String, String>> masterGameArrayList;
    private static ArrayList<HashMap<String, String>> answerArrayList;

    private static ArrayList<HashMap<String, String>> colorsArrayList;
    private static ArrayList<HashMap<String, String>> shapesArrayList;
    private static ArrayList<HashMap<String, String>> animalsArrayList;
    private static ArrayList<HashMap<String, String>> vehiclesArrayList;
    private static ArrayList<HashMap<String, String>> fruitsArrayList;
    private static ArrayList<HashMap<String, String>> vegArrayList;

    private static ArrayList<HashMap<String, String>> birdsArrayList;
    private static ArrayList<HashMap<String, String>> placesArrayList;
    private static ArrayList<HashMap<String, String>> professionArrayList;

    private static JSONObject alphabetJsonObj;
    //Ads Control Variables

    static ArrayList<HashMap<String, String>> monthsArrayList;
    static ArrayList<HashMap<String, String>> daysArrayList;
    static ArrayList<HashMap<String, String>> numbersArrayList;

    private static String soundNameStr;




    public static void setvehiclesArrayList(ArrayList<HashMap<String, String>> vehiclesArray) {
        vehiclesArrayList = vehiclesArray;
    }

    public static void setanimalsArrayList(ArrayList<HashMap<String, String>> animalsArray) {
        animalsArrayList = animalsArray;
    }

    public static void setshapesArrayList(ArrayList<HashMap<String, String>> shapesArray) {
        shapesArrayList = shapesArray;
    }

    public static void setcolorsArrayList(ArrayList<HashMap<String, String>> colorsArray) {
        colorsArrayList = colorsArray;
    }

    public static void setfruitsArrayList(ArrayList<HashMap<String, String>> fruitsArray) {
        fruitsArrayList = fruitsArray;
    }

    public static void setvegArrayList(ArrayList<HashMap<String, String>> vegArray) {
        vegArrayList = vegArray;
    }

    public static ArrayList<HashMap<String, String>> getVegArrayList() {
        return vegArrayList;
    }

    public static ArrayList<HashMap<String, String>> getVehiclesArrayList() {
        return vehiclesArrayList;
    }

    public static ArrayList<HashMap<String, String>> getAnimalsArrayList() {
        return animalsArrayList;
    }

    public static ArrayList<HashMap<String, String>> getShapesArrayList() {
        return shapesArrayList;
    }

    public static ArrayList<HashMap<String, String>> getColorsArrayList() {
        return colorsArrayList;
    }

    public static ArrayList<HashMap<String, String>> getFruitsArrayList() {
        return fruitsArrayList;
    }

    public static void setAlphabetList(JSONObject alphabetObj) {
        
        alphabetJsonObj = alphabetObj;
    }

    public static JSONObject getAlphabetList() {
        return alphabetJsonObj;
    }


    public static void setmonthsArrayList(ArrayList<HashMap<String, String>> monthsArray) {
       
        monthsArrayList = monthsArray;
    }

    public static void setdaysArrayList(ArrayList<HashMap<String, String>> daysArray) {
       
        daysArrayList = daysArray;
    }



    public static void setnumbersArrayList(ArrayList<HashMap<String, String>> numbersArray) {
    
        numbersArrayList = numbersArray;
    }

    public static ArrayList<HashMap<String, String>> getMonthsArrayList() {
        return monthsArrayList;
    }

    public static ArrayList<HashMap<String, String>> getDaysArrayList() {
        return daysArrayList;
    }

    public static ArrayList<HashMap<String, String>> getNumbersArrayList() {
        return numbersArrayList;
    }


    public static ArrayList<HashMap<String, String>> getAlphabetGame() {
        
        return alphabetGameArrayList;
    }



    public static ArrayList<HashMap<String, String>> getVehiclesGame() {
        
        return vehiclesGameArrayList;
    }


    public static ArrayList<HashMap<String, String>> getAnimalsGame() {
        
        return animalsGameArrayList;
    }



    public static ArrayList<HashMap<String, String>> getColorsGame() {
        
        return colorsGameArrayList;
    }


    public static ArrayList<HashMap<String, String>> getShapesGame() {
        
        return shapesGameArrayList;
    }

    public static ArrayList<HashMap<String, String>> getFruitsGame() {
        
        return fruitsGameArrayList;
    }

    public static ArrayList<HashMap<String, String>> getNumbersGame() {
        
        return numbersGameArrayList;
    }

    public static ArrayList<HashMap<String, String>> getVegetablesGame() {
        
        return vegetablesGameArrayList;
    }

    public static void setSightWordsArrayList(ArrayList<HashMap<String, String>> phonicsArray) {
        
        sightWordsArrayList = phonicsArray;
    }

    public static ArrayList<HashMap<String, String>> getSightWordsArrayList() {
        
        return sightWordsArrayList;
    }

    public static void setBodyPartsArrayList(ArrayList<HashMap<String, String>> bodyArray) {
        
        bodyPartsArrayList = bodyArray;
    }

    public static ArrayList<HashMap<String, String>> getBodyPartsArrayList() {
        
        return bodyPartsArrayList;
    }

    public static void setSolarSystemArrayList(ArrayList<HashMap<String, String>> solarArray) {
        
        solarSystemArrayList = solarArray;
    }

    public static ArrayList<HashMap<String, String>> getSolarSystemArrayList() {
        
        return solarSystemArrayList;
    }

    public static void setSoundName(String soundName) {
        
        soundNameStr = soundName;
    }

    public static String getSoundName() {
        
        return soundNameStr;
    }

    public static void setMasterGameObjArrayList(ArrayList<HashMap<String, String>> gameObjArrayList) {
        
        masterGameArrayList = gameObjArrayList;
    }

    public static ArrayList<HashMap<String, String>> getMasterGameObjArrayList() {
        
        return masterGameArrayList;
    }

    public static void setGameAnswerArrayList(ArrayList<HashMap<String, String>> gameObjArrayList) {
        
        answerArrayList = gameObjArrayList;
    }

    public static ArrayList<HashMap<String, String>> getGameAnswerArrayList() {
        
        return answerArrayList;
    }

    public static void setAlphabetGame(ArrayList<HashMap<String, String>> alphabetGameArray) {
        
        alphabetGameArrayList = alphabetGameArray;
    }

    public static void setVehiclesGame(ArrayList<HashMap<String, String>> vehiclesGameArray) {
        
        vehiclesGameArrayList = vehiclesGameArray;
    }

    public static void setAnimalsGame(ArrayList<HashMap<String, String>> animalsGameArray) {
        
        animalsGameArrayList = animalsGameArray;
    }

    public static void setColorsGame(ArrayList<HashMap<String, String>> colorsGameArray) {
        
        colorsGameArrayList = colorsGameArray;
    }

    public static void setShapesGame(ArrayList<HashMap<String, String>> shapesGameArray) {
        
        shapesGameArrayList = shapesGameArray;
    }

    public static void setFruitsGame(ArrayList<HashMap<String, String>> fruitsGameArray) {
        
        fruitsGameArrayList = fruitsGameArray;
    }

    public static void setNumbersGame(ArrayList<HashMap<String, String>> numbersGameArray) {
        
        numbersGameArrayList = numbersGameArray;
    }

    public static void setVegetablesGame(ArrayList<HashMap<String, String>> vegetablesGameArray) {
        
        vegetablesGameArrayList = vegetablesGameArray;
    }


    public static void setFactsArrayList(ArrayList<HashMap<String, String>> factsArray) {
        alphabetBean.factsArrayList = factsArray;
    }

    public static void setHabitsArrayList(ArrayList<HashMap<String, String>> habitsArray) {
        alphabetBean.habitsArrayList = habitsArray;
    }

    public static ArrayList<HashMap<String, String>> getFactsArrayList() {
        
        return factsArrayList;
    }

    public static ArrayList<HashMap<String, String>> getHabitsArrayList() {
        
        return habitsArrayList;
    }


    public static void setBirdsArrayList(ArrayList<HashMap<String, String>> arrayList) {
        birdsArrayList = arrayList;
    }

    public static void setPlacesArrayList(ArrayList<HashMap<String, String>> arrayList) {
        placesArrayList = arrayList;
    }

    public static void setProfessionArrayList(ArrayList<HashMap<String, String>> arrayList) {
        professionArrayList = arrayList;
    }

    public static ArrayList<HashMap<String, String>> getBirdsArrayList() {
        return birdsArrayList;
    }

    public static ArrayList<HashMap<String, String>> getPlacesArrayList() {
        return placesArrayList;
    }

    public static ArrayList<HashMap<String, String>> getProfessionArrayList() {
        return professionArrayList;
    }


    public static void setBirdsGame(ArrayList<HashMap<String, String>> birdsGame) {
        birdsGameArrayList = birdsGame;
    }

    public static ArrayList<HashMap<String, String>> getBirdsGame() {
        return birdsGameArrayList;
    }

}
