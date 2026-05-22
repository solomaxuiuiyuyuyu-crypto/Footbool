package com.football.controller;

import javafx.beans.property.SimpleStringProperty;

public class Row {
    private final SimpleStringProperty c0,c1,c2,c3,c4,c5,c6,c7,c8,c9;

    public Row(String... v) {
        c0=sp(v,0); c1=sp(v,1); c2=sp(v,2); c3=sp(v,3); c4=sp(v,4);
        c5=sp(v,5); c6=sp(v,6); c7=sp(v,7); c8=sp(v,8); c9=sp(v,9);
    }
    private SimpleStringProperty sp(String[] v, int i){return new SimpleStringProperty(i<v.length?v[i]:"");}

    public String c0(){return c0.get();} public String c1(){return c1.get();}
    public String c2(){return c2.get();} public String c3(){return c3.get();}
    public String c4(){return c4.get();} public String c5(){return c5.get();}
    public String c6(){return c6.get();} public String c7(){return c7.get();}
    public String c8(){return c8.get();} public String c9(){return c9.get();}

    public SimpleStringProperty c0Property(){return c0;} public SimpleStringProperty c1Property(){return c1;}
    public SimpleStringProperty c2Property(){return c2;} public SimpleStringProperty c3Property(){return c3;}
    public SimpleStringProperty c4Property(){return c4;} public SimpleStringProperty c5Property(){return c5;}
    public SimpleStringProperty c6Property(){return c6;} public SimpleStringProperty c7Property(){return c7;}
    public SimpleStringProperty c8Property(){return c8;} public SimpleStringProperty c9Property(){return c9;}
}
