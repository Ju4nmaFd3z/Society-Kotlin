package com.alanturing.society.feature.home.ui.component

import androidx.annotation.StringRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alanturing.society.R
import com.alanturing.society.feature.home.model.Categoria
import com.alanturing.society.feature.home.model.Oportunidad
import com.alanturing.society.core.ui.component.TarjetaCristal
import com.alanturing.society.core.ui.theme.AzulInterfaz
import com.alanturing.society.core.ui.theme.Nunito
import com.alanturing.society.core.ui.theme.TextoSecundario
import com.alanturing.society.core.ui.theme.TextoTerciario
import com.alanturing.society.core.ui.theme.TintaInterfaz

/**
 * Una oportunidad en la Home: categoría, etiqueta de confianza, título, motivo y cuántas
 * piezas propone. Al tocarla avisa con su id para abrir 11 · Campaña propuesta.
 */
@Composable
fun TarjetaOportunidad(
    oportunidad: Oportunidad,
    onClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    // El recorte va antes del clic para que la onda no se salga de las esquinas de TarjetaCristal
    TarjetaCristal(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .clickable { onClick(oportunidad.id) }
    ) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = stringResource(nombreDeCategoria(oportunidad.categoria)).uppercase(),
                modifier = Modifier.weight(1f),
                style = TextStyle(fontFamily = Nunito, fontWeight = FontWeight.Black, fontSize = 12.sp, letterSpacing = 1.sp, color = TextoTerciario)
            )
            EtiquetaConfianza(oportunidad.confianza)
        }
        Text(
            text = oportunidad.titulo,
            style = TextStyle(fontFamily = Nunito, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, lineHeight = 22.sp, color = TintaInterfaz)
        )
        Text(
            text = oportunidad.motivo,
            style = TextStyle(fontFamily = Nunito, fontWeight = FontWeight.Medium, fontSize = 14.sp, lineHeight = 20.sp, color = TextoSecundario)
        )
        Text(
            text = pluralStringResource(R.plurals.home_piezas_sugeridas, oportunidad.piezasSugeridas, oportunidad.piezasSugeridas),
            style = TextStyle(fontFamily = Nunito, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp, color = AzulInterfaz)
        )
    }
}

@StringRes
private fun nombreDeCategoria(categoria: Categoria): Int = when (categoria) {
    Categoria.PRODUCTO -> R.string.home_categoria_producto
    Categoria.EXPERIENCIA -> R.string.home_categoria_experiencia
    Categoria.NOVEDAD -> R.string.home_categoria_novedad
    Categoria.PARTICIPACION -> R.string.home_categoria_participacion
    Categoria.EVENTO -> R.string.home_categoria_evento
    Categoria.FIDELIZACION -> R.string.home_categoria_fidelizacion
}
