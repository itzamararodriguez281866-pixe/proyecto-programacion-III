/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.proyectofinal_programacion3_281866;

import java.util.List;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

/**
 *
 * @author puma_
 */
public class Busqueda {

    static void getData(JTextField txtFolio, JComboBox cmbPrioridadBusqueda, JComboBox cmbEstado, JTable tblBusqueda, JLabel lblSolicitudesRegistradas, File archivo) throws IOException {
        //Obtenemos los valores de los filtros
        String filtroUno = txtFolio.getText();
        
        if (!filtroUno.isEmpty()) {
            
            //se puede escribir 1 o 001 y lo convierte a ST001
            if (filtroUno.matches("^\\d{1,3}$")) {
                int numero = Integer.parseInt(filtroUno);
                filtroUno = String.format("ST%03d", numero);
                txtFolio.setText(filtroUno);
            } 
            //convierte a mayusculas 
            else if (filtroUno.toUpperCase().matches("^ST\\d{3}$")) {
                filtroUno = filtroUno.toUpperCase();
                txtFolio.setText(filtroUno);
            } 
            else {
                JOptionPane.showMessageDialog(null, 
                    "Debe ser un número (ej: 1, 001) o con formato exacto 'ST001'.", 
                    "Error de entrada", 
                    JOptionPane.ERROR_MESSAGE);
                return;
            }
        }
        
        
        //Cast sirve para indicar explicitamente que tipo de dato estas recuperando
        String filtroDos = (String) cmbPrioridadBusqueda.getSelectedItem();
        String filtroTres = (String) cmbEstado.getSelectedItem();
        
        //Obtenemos la tabla busqueda
        DefaultTableModel modelo = (DefaultTableModel) tblBusqueda.getModel();
        modelo.setRowCount(0);

        if (!archivo.exists()) {
            return;
        }
        
        
    //leemos el archivo y regresamos los datos filtrados
        try (BufferedReader br = new BufferedReader(new FileReader(archivo))) {
            String linea;
            while ((linea = br.readLine()) != null) {
                String[] datos = linea.split("\\|");
                //si cumple con los 8 datos ingresados (validos) agrega los datos a la tabla
                if (datos.length == 8
                        && (filtroUno.equals("") || filtroUno.equals(datos[0]))
                        && (filtroDos.equals(" ") || filtroDos.equals(datos[5]))
                        && (filtroTres.equals(" ") || filtroTres.equals(datos[7]))) {

                    modelo.addRow(datos);
                }
            }        
        } 
    }

    static void actualizar(File archivo, String folio, String nuevoValor) throws IOException{
        if (!archivo.exists()) {
            return;
        }
        //Lista para guardar las lineas con sus cambios
        List<String> lineas = new ArrayList<>();
        //leemos los dayos para actualizar el correspondiente segun su folio
        try (BufferedReader br = new BufferedReader(new FileReader(archivo))) {
            String linea;
            while ((linea = br.readLine()) != null) {
                String[] datos = linea.split("\\|");
                //si cumple con los 8 datos ingresados (validos) agrega los datos a la tabla
                if (datos.length == 8) {
                    if( folio.equals(datos[0])){
                        datos[7] = nuevoValor;
                    }
                    linea = String.join("|", datos);                    
                }               
                lineas.add(linea);
            }            
        }
        //Escribimos de nuevo el archivo, toda la informacion.
        try(BufferedWriter bw = new BufferedWriter(new FileWriter(archivo, false))){
            for(String linea : lineas){
                bw.write(linea);
                bw.newLine();
            }
        }
    }
}
