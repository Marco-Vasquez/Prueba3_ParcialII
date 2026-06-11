/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package prueba3_parcialii;
import java.io.File;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.util.Calendar;
import java.util.Date;
/**
 *
 * @author andres
 */
public class EmpleadoManager {
    private RandomAccessFile rcods,remps;
    /*
    Formato:
    1. Codigo.emp
    int code
    2. Empleado.emp
    int code;
    String name;
    double salary;
    long cdate;
    long tdate
    */
    public EmpleadoManager(){
        try{
            File mf=new File("company");
            mf.mkdir();
            rcods=new RandomAccessFile("company/codigo.emp","rw");
            remps=new RandomAccessFile("company/empleado.emp","rw");
            initCodes();
        }catch(IOException e){
            System.out.println(e.getMessage());
        }
    }
    private void initCodes()throws IOException{
        if(rcods.length()==0){
            rcods.writeInt(1);
        }
    }
    private int getCode()throws IOException{
        rcods.seek(0);
        int codigoActual=rcods.readInt();
        rcods.seek(0);
        rcods.writeInt(codigoActual+1);
        return codigoActual;
    }
    public void addEmployee(String nombre,double salario)throws IOException{
        if(salario<=0){
            System.out.println("El salario debe ser mayor a cero");
            return;
        }
        int nuevoCodigo=getCode();
        remps.seek(remps.length());
        remps.writeInt(nuevoCodigo);
        remps.writeUTF(nombre);
        remps.writeDouble(salario);
        remps.writeLong(Calendar.getInstance().getTimeInMillis());
        remps.writeLong(0);
        createEmployeeFolder(nuevoCodigo);
        System.out.println("Empleado "+nombre+" agregado con código "+nuevoCodigo);
    }
    private String employeeFolder(int codigo){
        return "company/empleado"+codigo;
    }
    private RandomAccessFile salesFilefor(int codigo)throws IOException{
        String rutaCarpeta=employeeFolder(codigo);
        int yearActual=Calendar.getInstance().get(Calendar.YEAR);
        String rutaArchivo=rutaCarpeta+"/venta"+yearActual+".emp";
        return new RandomAccessFile(new File(rutaArchivo),"rw");
    }
    /*
    Formato
    ventaAño.emp
    double monto;
    boolean pago
    */
    private void createSaleFileFor(int codigo)throws IOException{
        RandomAccessFile archivoVentas=salesFilefor(codigo);
        if(archivoVentas.length()==0){
            for(int mes=0;mes<12;mes++){
                archivoVentas.writeDouble(0);
                archivoVentas.writeBoolean(false);
            }
        }
        archivoVentas.close();
    }
    private void createEmployeeFolder(int codigo)throws IOException{
        File carpetaEmpleado=new File(employeeFolder(codigo));
        carpetaEmpleado.mkdir();
        createSaleFileFor(codigo);
    }
    private long findEmployee(int codigo)throws IOException{
        remps.seek(0);
        while(remps.getFilePointer()<remps.length()){
            long posicionInicio=remps.getFilePointer();
            int codigoLeido=remps.readInt();
            remps.readUTF();
            remps.skipBytes(24);
            if(codigoLeido==codigo)
                return posicionInicio;
        }
        return -1;
    }
    public void employeeList()throws IOException{
        remps.seek(0);
        while(remps.getFilePointer()<remps.length()){
            int codigo=remps.readInt();
            String nombre=remps.readUTF();
            double salario=remps.readDouble();
            Date fechaContrato=new Date(remps.readLong());
            long fechaDespido=remps.readLong();
            if(fechaDespido==0){
                System.out.println(codigo+" - "+nombre+" - Lps. "+salario+" - Contratado el: "+fechaContrato);
            }
        }
    }
    private boolean isEmployeeActive(int codigo)throws IOException{
        long posicion=findEmployee(codigo);
        if(posicion==-1)
            return false;
        remps.seek(posicion);
        remps.readInt();
        remps.readUTF();
        remps.skipBytes(16);
        long fechaDespido=remps.readLong();
        return fechaDespido==0;
    }
    public boolean fireEmployee(String code)throws IOException{
        int codigo=Integer.parseInt(code);
        long posicion=findEmployee(codigo);
        if(posicion==-1){
            System.out.println("No se pudo despedir: empleado no encontrado");
            return false;
        }
        remps.seek(posicion);
        remps.readInt();
        String nombre=remps.readUTF();
        remps.skipBytes(16);
        long fechaDespido=remps.readLong();
        if(fechaDespido!=0){
            System.out.println("No se pudo despedir: empleado ya despedido");
            return false;
        }
        remps.seek(remps.getFilePointer()-8);
        remps.writeLong(new Date().getTime());
        System.out.println("Despidiendo a "+nombre);
        return true;
    }
    public void addSaleToEmployee(String code,double monto)throws IOException{
        int codigo=Integer.parseInt(code);
        if(monto<=0){
            System.out.println("El monto debe ser mayor a cero");
            return;
        }
        if(findEmployee(codigo)==-1){
            System.out.println("Empleado no encontrado");
            return;
        }
        if(!isEmployeeActive(codigo)){
            System.out.println("No se puede agregar venta: empleado despedido");
            return;
        }
        RandomAccessFile archivoVentas=salesFilefor(codigo);
        int mesActual=Calendar.getInstance().get(Calendar.MONTH);
        long posicionMes=(long)mesActual*9;
        archivoVentas.seek(posicionMes);
        double ventasAnteriores=archivoVentas.readDouble();
        archivoVentas.seek(posicionMes);
        archivoVentas.writeDouble(ventasAnteriores+monto);
        archivoVentas.close();
        System.out.println("Venta de Lps. "+monto+" agregada al mes "+(mesActual+1));
    }
    public RandomAccessFile billsFilefor(String code)throws IOException{
        int codigo=Integer.parseInt(code);
        if(findEmployee(codigo)==-1){
            System.out.println("Empleado no encontrado");
            return null;
        }
        String rutaCarpeta=employeeFolder(codigo);
        String rutaRecibos=rutaCarpeta+"/recibos.emp";
        File archivoRecibos=new File(rutaRecibos);
        if(!archivoRecibos.exists()){
            archivoRecibos.createNewFile();
        }
        return new RandomAccessFile(archivoRecibos,"rw");
    }
    public boolean isEmployeePayed(String code)throws IOException{
        int codigo=Integer.parseInt(code);
        RandomAccessFile archivoVentas=salesFilefor(codigo);
        int mesActual=Calendar.getInstance().get(Calendar.MONTH);
        long posicionMes=(long)mesActual*9;
        archivoVentas.seek(posicionMes);
        archivoVentas.skipBytes(8);
        boolean estaPagado=archivoVentas.readBoolean();
        archivoVentas.close();
        return estaPagado;
    }
    public void payEmployee(String code)throws IOException{
        int codigo=Integer.parseInt(code);
        if(findEmployee(codigo)==-1){
            System.out.println("No se pudo pagar");
            return;
        }
        if(!isEmployeeActive(codigo)){
            System.out.println("No se pudo pagar");
            return;
        }
        if(isEmployeePayed(code)){
            System.out.println("No se pudo pagar");
            return;
        }
        Calendar calendario=Calendar.getInstance();
        int yearActual=calendario.get(Calendar.YEAR);
        int mesActual=calendario.get(Calendar.MONTH);
        RandomAccessFile archivoVentas=salesFilefor(codigo);
        try{
            long posicionMes=(long)mesActual*9;
            archivoVentas.seek(posicionMes);
            double ventasMes=archivoVentas.readDouble();
            long posicionEmpleado=findEmployee(codigo);
            remps.seek(posicionEmpleado);
            remps.readInt();
            String nombreEmpleado=remps.readUTF();
            double salarioBase=remps.readDouble();
            double sueldo=salarioBase+(ventasMes*0.10);
            double deduccion=sueldo*0.035;
            double totalPago=sueldo-deduccion;
            RandomAccessFile archivoRecibos=billsFilefor(code);
            if(archivoRecibos==null){System.out.println("No se pudo pagar");return;}
            archivoRecibos.seek(archivoRecibos.length());
            archivoRecibos.writeLong(calendario.getTimeInMillis());
            archivoRecibos.writeDouble(sueldo);
            archivoRecibos.writeDouble(deduccion);
            archivoRecibos.writeInt(yearActual);
            archivoRecibos.writeInt(mesActual);
            archivoRecibos.close();
            archivoVentas.seek(posicionMes+8);
            archivoVentas.writeBoolean(true);
            System.out.printf("Empleado %s se le pago Lps. %.2f%n",nombreEmpleado,totalPago);
        }finally{
            archivoVentas.close();
        }
    }
    public void printEmployee(String code)throws IOException{
        int codigo=Integer.parseInt(code);
        long posicionEmpleado=findEmployee(codigo);
        if(posicionEmpleado==-1){
            System.out.println("Empleado no encontrado");
            return;
        }
        if(!isEmployeeActive(codigo)){
            System.out.println("Empleado despedido");
            return;
        }
        remps.seek(posicionEmpleado);
        int codigoEmpleado=remps.readInt();
        String nombreEmpleado=remps.readUTF();
        double salarioEmpleado=remps.readDouble();
        Date fechaContrato=new Date(remps.readLong());
        remps.skipBytes(8);
        System.out.println("Código: "+codigoEmpleado);
        System.out.println("Nombre: "+nombreEmpleado);
        System.out.println("Salario: Lps. "+salarioEmpleado);
        System.out.println("Fecha de contratación: "+fechaContrato);
        RandomAccessFile archivoVentas=salesFilefor(codigo);
        try{
            archivoVentas.seek(0);
            double totalVentasAnio=0;
            for(int mes=0;mes<12;mes++){
                double ventasMes=archivoVentas.readDouble();
                archivoVentas.skipBytes(1);
                System.out.println("Mes "+(mes+1)+" : "+ventasMes);
                totalVentasAnio+=ventasMes;
            }
            System.out.println("Total de ventas del año: "+totalVentasAnio);
        }finally{
            archivoVentas.close();
        }
        RandomAccessFile archivoRecibos=billsFilefor(code);
        if(archivoRecibos==null){System.out.println("Total de pagos realizados: 0");return;}
        try{
            archivoRecibos.seek(0);
            int totalPagos=0;
            while(archivoRecibos.getFilePointer()+32<=archivoRecibos.length()){
                archivoRecibos.skipBytes(32);
                totalPagos++;
            }
            System.out.println("Total de pagos realizados: "+totalPagos);
        }finally{
            archivoRecibos.close();
        }
    }
}
