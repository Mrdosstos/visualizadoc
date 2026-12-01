package br.com.mrdosstos.visualizadoc.pdf

import com.tom_roush.pdfbox.pdmodel.PDDocument
import com.tom_roush.pdfbox.pdmodel.PDPage
import com.tom_roush.pdfbox.pdmodel.encryption.AccessPermission
import com.tom_roush.pdfbox.pdmodel.encryption.InvalidPasswordException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class PdfComSenhaTest {

    @get:Rule val pasta = TemporaryFolder()

    private fun pdfSemSenha() = pasta.newFile("aberto.pdf").also { arquivo ->
        PDDocument().use { it.addPage(PDPage()); it.save(arquivo) }
    }

    private fun gravar(permissoes: AccessPermission) = pasta.newFile("protegido.pdf").also { destino ->
        destino.outputStream().use { PdfEditavel.gravarComSenha(pdfSemSenha(), it, "1234", permissoes) }
    }

    @Test fun regravaExigindoAMesmaSenha() {
        val destino = gravar(AccessPermission.getOwnerAccessPermission())
        try {
            PDDocument.load(destino).close()
            throw AssertionError("Abriu sem senha")
        } catch (_: InvalidPasswordException) {
        }
        PdfEditavel.abrir(destino, "1234").use {
            assertEquals(1, it.totalPaginas)
            assertTrue(it.podeEditar)
        }
    }

    @Test fun mantemRestricoesDoOriginal() {
        val restrito = AccessPermission().apply { setCanModify(false) }
        PdfEditavel.abrir(gravar(restrito), "1234").use { assertFalse(it.podeEditar) }
    }
}
