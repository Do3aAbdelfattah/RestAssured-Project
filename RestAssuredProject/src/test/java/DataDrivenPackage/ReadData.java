package DataDrivenPackage;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.FileInputStream;
import java.io.IOException;

public class ReadData
{
    /**
     * Reads data from an Excel file and returns it as a 2D array of Objects.
     *
     * @param filePath Path to the Excel file
     * @param sheetName Name of the sheet to read data from
     * @return 2D Object array containing the data from the Excel sheet
     * @throws IOException if an I/O error occurs
     */
    public static Object[][] readExcelData(String filePath, String sheetName) throws IOException
    {
        try (FileInputStream fileInputStream = new FileInputStream(filePath);
             XSSFWorkbook workbook = new XSSFWorkbook(fileInputStream))
        {
            Sheet sheet = workbook.getSheet(sheetName);
            int rowCount = sheet.getPhysicalNumberOfRows();
            int columnCount = sheet.getRow(0).getPhysicalNumberOfCells();

            Object[][] data = new Object[rowCount - 1][columnCount];

            for (int i = 1; i < rowCount; i++) // Skip header row
            {
                Row row = sheet.getRow(i);
                for (int j = 0; j < columnCount; j++)
                {
                    Cell cell = row.getCell(j);
                    data[i - 1][j] = getCellValue(cell);
                }
            }
            return data;
        }
    }
    /**
     * Retrieves the value of a cell and formats it appropriately.
     *
     * @param cell The cell to retrieve the value from
     * @return The cell value as a string
     */
    private static String getCellValue(Cell cell) {
        if (cell == null) {
            return "";
        }
        switch (cell.getCellType()) {
            case STRING:
                return cell.getStringCellValue();
            case NUMERIC:
                // Handle numeric values
                return String.valueOf((long) cell.getNumericCellValue()); // Converts to long to avoid scientific notation
            case BOOLEAN:
                return Boolean.toString(cell.getBooleanCellValue());
            case FORMULA:
                return cell.getCellFormula(); // Handle formulas if needed
            default:
                return "";
        }
    }
}
