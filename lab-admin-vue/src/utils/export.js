import html2canvas from 'html2canvas'
import jsPDF from 'jspdf'

/**
 * 将 HTML 元素导出为 PDF
 * @param {HTMLElement} element - 要导出的 HTML 元素
 * @param {string} fileName - 导出的文件名
 */
export const exportToPdf = async (element, fileName = 'report.pdf') => {
  try {
    const canvas = await html2canvas(element, {
      scale: 2,
      useCORS: true,
      logging: false
    })
    
    const imgData = canvas.toDataURL('image/png')
    const pdf = new jsPDF('p', 'mm', 'a4')
    
    const imgWidth = 210
    const pageHeight = 297
    const imgHeight = (canvas.height * imgWidth) / canvas.width
    
    let heightLeft = imgHeight
    let position = 0
    
    pdf.addImage(imgData, 'PNG', 0, position, imgWidth, imgHeight)
    heightLeft -= pageHeight
    
    while (heightLeft >= 0) {
      position = heightLeft - imgHeight
      pdf.addPage()
      pdf.addImage(imgData, 'PNG', 0, position, imgWidth, imgHeight)
      heightLeft -= pageHeight
    }
    
    pdf.save(fileName)
  } catch (error) {
    console.error('PDF export failed:', error)
    throw error
  }
}
