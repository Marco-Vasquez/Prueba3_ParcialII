/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package prueba3_parcialii;

import java.io.IOException;
import java.util.Scanner;

/**
 *
 * @author andres
 */
public class Prueba3_ParcialII {

    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) {
        // TODO code application logic here
        Scanner lea=new Scanner(System.in);
        EmpleadoManager mg=new EmpleadoManager();
        int opcion=0;
        do{
            System.out.println("\nMENU\n");
            System.out.println("1. Agregar Empleado");
            System.out.println("2. Listar Empleados No Despedidos");
            System.out.println("3. Agregar Venta a Empleado");
            System.out.println("4. Pagar Empleado");
            System.out.println("5. Despedir Empleado");
            System.out.println("6. Imprimir Empleado");
            System.out.println("7. Salir");
            System.out.print("Escoja una opción: ");
            try{
                opcion=Integer.parseInt(lea.nextLine().trim());
                switch(opcion){
                    case 1:
                        System.out.print("Nombre: ");
                        String nombreNuevo=lea.nextLine();
                        System.out.print("Salario base: ");
                        double salarioNuevo=Double.parseDouble(lea.nextLine().trim());
                        mg.addEmployee(nombreNuevo,salarioNuevo);
                        break;
                    case 2:
                        mg.employeeList();
                        break;
                    case 3:
                        System.out.print("Código del empleado: ");
                        String codigoVenta=lea.nextLine().trim();
                        System.out.print("Monto de venta: ");
                        double montoVenta=Double.parseDouble(lea.nextLine().trim());
                        mg.addSaleToEmployee(codigoVenta,montoVenta);
                        break;
                    case 4:
                        System.out.print("Código del empleado: ");
                        String codigoPago=lea.nextLine().trim();
                        mg.payEmployee(codigoPago);
                        break;
                    case 5:
                        System.out.print("Código del empleado: ");
                        String codigoDespido=lea.nextLine().trim();
                        mg.fireEmployee(codigoDespido);
                        break;
                    case 6:
                        System.out.print("Código del empleado: ");
                        String codigoImprimir=lea.nextLine().trim();
                        mg.printEmployee(codigoImprimir);
                        break;
                    case 7:
                        System.out.println("Hasta luego.");
                        break;
                    default:
                        System.out.println("Opción inválida.");
                }
            }catch(NumberFormatException e){
                System.out.println("Entrada inválida, ingrese un número.");
            }catch(IOException e){
                System.out.println("Error: "+e.getMessage());
            }
        }while(opcion!=7);
    }
}