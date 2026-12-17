@file:OptIn(kotlin.io.encoding.ExperimentalEncodingApi::class)

package com.prolinux.vpn.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

/**
 * Brief brand splash shown once on app entry: the P/bird logo and the
 * ProLinux VPN name on the logo's dark navy, for about two seconds.
 * The app content composes underneath so startup is not delayed, and a
 * tap skips it immediately.
 */
@Composable
fun BrandSplashHost(content: @Composable () -> Unit) {
    var visible by rememberSaveable { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        if (visible) {
            delay(2000)
            visible = false
        }
    }

    Box(Modifier.fillMaxSize()) {
        content()
        AnimatedVisibility(visible = visible, exit = fadeOut()) {
            Box(
                Modifier
                    .fillMaxSize()
                    .background(Color(0xFF0A1220))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                    ) { visible = false },
                contentAlignment = Alignment.Center,
            ) {
                val logoBytes = remember { kotlin.io.encoding.Base64.decode(LOGO_BASE64) }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    coil3.compose.AsyncImage(
                        model = logoBytes,
                        contentDescription = "ProLinux VPN",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(190.dp)
                            .clip(RoundedCornerShape(44.dp)),
                    )
                    Spacer(Modifier.height(22.dp))
                    Text(
                        text = "ProLinux VPN",
                        color = Color.White,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.5.sp,
                    )
                }
            }
        }
    }
}

// The P/bird logo (480px JPEG, base64) is embedded as text because the
// repository push path only carries UTF-8 files; decoded once for the splash.
private const val LOGO_BASE64: String =
        "/9j/4AAQSkZJRgABAQAAAQABAAD/2wBDAAYEBAUEBAYFBQUGBgYHCQ4JCQgICRINDQoOFRIWFhUSFBQXGiEcFxgfGRQUHScdHyIj" +
        "JSUlFhwpLCgkKyEkJST/2wBDAQYGBgkICREJCREkGBQYJCQkJCQkJCQkJCQkJCQkJCQkJCQkJCQkJCQkJCQkJCQkJCQkJCQkJCQk" +
        "JCQkJCQkJCT/wAARCAHgAeADASIAAhEBAxEB/8QAHQABAQACAwEBAQAAAAAAAAAAAAECAwQGBwgFCf/EAFEQAAIBAgMFAwYHCwoF" +
        "BAMAAAABAgMEBQYRBxIhMUFRYXEIEyIygZEUQlKhsbLBFSMkQ1Zic4KSlNEWFxgzY3J0orPSJTZERlMmNFTCk+Hw/8QAHAEBAAID" +
        "AQEBAAAAAAAAAAAAAAEDBAUGAgcI/8QAOxEBAAIBAgMECAUDAwMFAAAAAAECAwQRBRIhBjFBURMyYXGBkaGxFCIzwdEj4fAHFUIk" +
        "NPFDUnKCov/aAAwDAQACEQMRAD8A+aNQQGax11IAAAAAAAAABSAABoUIBoBqTmBfAhQBAABdSAACkAFGgGpIgKQgUAgFCIVAANSA" +
        "UnIF6ACAAUciIoAgAF1A9gAmhQAAAAg1KQCh8ialAAAAgwhoAQAAAACAACkAAF6kAFIUgAAAABqAAAAAAAAEgACDkCkCQAoQEAAA" +
        "AAAAAAAAAAUgArQ1A0AIgAADoAKCFAagIAANSACkKgIAALpwIXmGBCkAFHQgAvMBgCAAAAABSAAAAAAAAAJAAAAAQaAAAAAKiMAA" +
        "AAAAAAAAAAAAAAAAAAAACTxKBwCDQnQpGBQABEUiKBBoUANAQagCjUIAANAIAABSACk1KAAIAAACQAAAAEAACQABAAAAACQAAAAE" +
        "AAAAAAAAAACQABAAAkAAQAAAAAAAAAAAAAKgRFAhSaF0AgAAoIUAPYBqBAAABQBC9QOoEAASAAAAAAAAAAAAAgAAAAAAAAAASAAI" +
        "AAEgAS1korjJ8kubAA/aw7JWZMWSlZYHf1YP47pOMffLRH79rsZzdcJOpbWlqn/5rmOvujqXU0+W/q1mfgwc3E9Hg6ZctYn3xu6M" +
        "D0ylsIxqS++4th1PujGcvsRyFsHu9PTx62T7raT+0vjh2pn/AIMG3aXhkf8ArR8p/h5WD1Gewq8S9DHbZvvt5L7Th19iONU0/NYl" +
        "h1V9j34fYyZ4bqY/4SmnaPhtu7NH1j9nnQO4XWyjNdtq42VC4S/8NeL+Z6H4OIZcxnCtfhuFXtBL40qL3feuBRfTZaetWY+DYYeI" +
        "abN0xZKz7ph+aAUoZaAAAAAAACF0AQAhQAAfIDUCAFAhSF0AEKQAAAABQAAAgAAAAJAAAGgL7QhAADcAAApAAAAAAA3AAEgHTU71" +
        "kvZDj2bFC6rQ+5mHS4q4rxe9UX5kOb8Xoj3THa88tY3Yur1uDR45y6i8Vr7f86/B0VLiu87jlzZRmnMkYVadj8CtZcVXvNaaa7VH" +
        "1n7j3TK2zPLeUlGpa2Subxc7u50nU17ukfYvadnnLV95tsHC9+uSfk+e8S7f9ZpoKf8A2t+0fzPweV4JsFwWy3Z4ve3OI1Fzp0/v" +
        "NP5tZP3o71heWcEwKCjhuFWVrp8aFJb37T4/OfrSNUmbbDpcWP1auM1fGddrJ/r5ZmPLuj5R0YzevN6+JqkZSZrkzMqwqwxka5My" +
        "kzXJlsLqwxk9TXIykzXJlsLqwwlxNcnproZyZrkyyIXVfjYplbBMY1d7hdrVk/jqG5P9qOjOl4xsftKms8IvqlvLpSuFvx/aXFfO" +
        "ekSNUmU5uH6fN69I+zcaPi2s023osk7eXfHyl4DjWUMawBuV7ZT8yvx9L06fvXL26H4p9KSaaa7Vo+86fmDZzhGLqdW2j8AuXx36" +
        "S9CT74fw0NFquzto/Np539k9/wA3YaDtZS+1dVXb2x3fL/y8bB+vj+VsTy5V3b2jrSb0hXp8acvb0fcz8g53JjvjtNLxtLrsWamW" +
        "sXxzvE+QACtYAAIUaE6l1AADUAQDUCgAAQo5gQAAXQAAEBqAIAAkAABFIAgAASAAAAAgAASAAAAABz8EwLEsx4hTw/CrSpdXNTlG" +
        "HKK+VJ8ku9n6uSMiYpnnEfg1jHzdtTa+EXU16FFfbJ9I/Qj6Yynk7CcmYarLC6Ci3o6tefGpXl2yf0LkjM02ktl6z0hyvaLtTg4X" +
        "X0VPzZZ8PCPbP8d8/V1HIexfCssqlfYwqeJ4mtJJSWtCg/zYv1n+c/YkeiyZlJmuRvsOGuONqw+N67iWp1+X02ptzT9I90eDGTNU" +
        "mZyZrkzIqx6wwkzVIzkzXJl1YXVhhJmuTM5cDVJlkQvrDCTMGyyZrbLohdEMZM1ykZSZqky2IW1hJM1SZkzXJlsQvrDGTNcmZSZr" +
        "ky2IW1hhJmuTM5M1yZbWF1Wm5o0rmlOlWpwq0prSUJrWMl3o84zVs3dFTvMDjKcFxlaN6tf3H18Hx7NT0hvQ1yZj6zh+HV05ckdf" +
        "CfGG14fxHPo782KenjHhL58knFtNNNPRp80Q9XzfkqhjkZ3dooUb9LVvlGt3S7H3+88suLera150K9OVOrTe7KElo0zguIcNy6O/" +
        "LfrE90+b6Nw7iWLW05qdJjvjyawAa5sBgFAgAAuhNOJRqADYAAhR1AgLoABAAKQqIAAAAABIAAgAAAABIXQhdQhAAEgAAHaMgZCv" +
        "8+Yt8GoN0LOjpK6umtVTj2Ltk+i9r4H5+VMr3+b8boYTYR9Op6VSo16NGC5zl3L53oj6syxlrD8pYNQwrDae7SpLWU361WfWcn1b" +
        "/wD0Zuk0vpZ3t3OR7VdpK8Mxeiw9ctu72R5z+zbgOA4flrC6OGYZbxoW1FcFzcn1lJ9ZPqznspjI3sRERtD4lkyXy3m953meszLC" +
        "TNbZk2YSZbV6qwkapMzkzXItqtq1yNcjZI1SLYX1a5M1yZnI1yZbWF1YYM1yM5M1SZdELqsJM1SNkmamy2sLqwwbMJMyka2y2F1Y" +
        "YSZrkzORqky2sLqwxka5MykzVJltYXVhhJmuTMpM1yZdEL6wxbOs5uyrTx6h5+go076mvRlyVRfJl9jOyNmuTPGo0uPUY5xZI3iW" +
        "ZpNRfT5IyY52mHhdWlOhVlSqwlCcG4yjJaNNdGYHouessq+pSxO0p/hNNffYx/GRXXxXzo86PmfEeH30Wacdu7wnzh9J0Gtpq8UZ" +
        "K9/jHlIAUwGYnQFAEAAFAIBQPAIACFAgKEAA8QBAAAAASFIUIQAAUEKBAOQAAAJDKlSqV6kKVKEp1JyUYxitXJt6JLvMT17YLkf7" +
        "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" +
        "iyLnzHtneOQxjAbyVCstFVpS40riHyKkeq+dc00feOzHaJhu07KtvjuHa0pN+aubaUtZW9ZL0oPtXFNPqmmfzsPZPJazxUyttIo4" +
        "RVrONhj0fgs4N8FXSbpS8ddY/rFeSu8bvdJfbhCrkDGWiAAAAADwDyyrDzuQMIvUuNvikY+ydKa+xHv54t5W1LzmyOpL/wAeIW0v" +
        "na+09U9aET3PigpCmWoNBqAAAAAAaAAAAA1GoADUAQABIUgCFBCoCMFAAhSBIAAJL1X4M+x8sf8ALGEf4Kh/pxPjl+q/Bn2Nln/l" +
        "nCP8FQ/04mz4Z61nzf8A1G/Qwe+ftD9FmEjJmEmbqIfK6wwkzCRlJmtlkQtiGEjqGe880Mq23mKG5VxOrHWnTfFUl8uX2Lr4G/PW" +
        "eLfKdn5unuVcRrR+80XxUV8uXd3dTwi9vrjEbqrd3dadavVk5TnJ6uTN1w7Qeln0mT1fv/Z2PZ3gE6mY1Goj8nhHn/b7sbu6r31x" +
        "UubmrOrWqycpzm9XJ9rNIB0sRt0h9HiIiNoDRN6zZyEcZ+tqaTjdv6da+1bi7wjMjGRzUwuYnGuq7prdh6z+Y2XNbzUeHrPkcvJW" +
        "Xqmbc02GEayUK9TWtNc4048Zv3LTxaNZrNTMT6GnfKybUxY7Z8s7VrEzPuh2zZpsjrZ0tnimKXFayw1txouml5y4a4NrXgort6s6" +
        "xn7KqyZme5weNz8Jp04wqQqNaScZLVKS7T6Mz3mey2d5Rda0o0oVYxVtY2+no72nDh8mKWr8O88j2cbOLjaVcXmYMy3l27WdRpVI" +
        "ySqXNTq9WnpFcuC7lyMPNp6xtip1t4y5DhXaDUZPTcU1luTTx0rXbrM7+HjM+f8AEPLgdo2kZStsk5qq4VaXM7i381CtB1NN+Clr" +
        "6MtOb4c+xo65ChVqwc4Uqk4rnKMG0vajAtSa2ms98O40+px6jDXPjn8toiY+LXoZUoKdSEZTUIykk5PlFN8/YbLGlRuLy3pXFXzV" +
        "CpVhGpU+RFtJy9i1Z9AZv2JYBc5clLLNt5jEKFPfozVWU1daLXdk22m2uTWnHToW4sFskTNfBreJ8c03DsmPHqN45+kT4R7/AJsM" +
        "d2D4Bd5dUcCc6WIwpqVK5nWcoXL0+N0Sl0a0017DwC7tK9jc1bW6pTo16M3TqU5rRxkno0z2fYNnm5lczyniVWTioynZec5wcfWp" +
        "eHNpdNGjheUJleNpiVpmK3pqMLz7xcaL8ZFaxl7Y8P1TJzY6XxRlxxt5uc4PxDV6LiVuF6+/PzdaWn5/Xy8JjaHkB+hl7EKmEY9h" +
        "mI0m1UtLujXi10cakX9h+ecixozub62o003OpWpwiu1uSS+k18u7h/TeLTWvaUxhHdgl2LQyMJkAAAAAAeM+VnUUNkNeL+Pf2sf8" +
        "7f2Hsx4R5Yt6qGzWwtU9JXOK0uHdGnUk/sPVPWhE9z42ABlqFBABQAAA6gAQoAnQFfIcwJoUhQINAXUCAAAAUATqUgSpCkCAABKS" +
        "9V+DPsfLPDLOE/4Kh/pxPjiXqvwZ9i5ZeuWsI0/+FQ/04m04Z61nzj/UX9DB75+0P0JMwbLJmDZu4h8siGMmdYztnS2ynY6rcrX9" +
        "ZPzFBv8AzS/NXzm/OOb7XKtjvy3at5VT8xQ19Z/KfZFfPyPBsVxG6xe9q3t7WdavVespP6EuiXRG44dw+c08+T1fu6zs/wABnV2j" +
        "Pnj+nH/6/t5/JxsRv7rE72reXlaVavVlvTnLm3/DuOKZyRidRERHSH06sRWIivSIQoHtJeiWii2cc31H6DNJzfGrb5K18oW4+5PA" +
        "wqSUIOUnokZvuOBf1dZKmunFnO6rNGHHN2RjrzW2capUlUm5Pr8x635OmHQrY7i2ISjrK3toUoPs35av5oHkR7F5OF5GGKY3aN+l" +
        "UoUqqXaoyaf1kc/pbc2eJs13azmrwjPyeUfLeN/o4flD4pO6zPY4dCTcbS085u9N+o3x90Ynr9LzGRdn0ZQprcwvD9/d+XOMNXr4" +
        "y+k8b8oKxnZ5zt77RuN1ZQcX+dCUk19HvPZsUt1nLIFxC2kpPEsO1paPnKUNUvfojPxb+lyT4uD4pFI4Xw6k/pTP5vf03+9ngGz7" +
        "Aam0zPUnjdapWg1K8vJb2jqJNJRT6JtpcOSXA+mbKwtcOtKdnZW9K2t6a3Y0qUFGKXgj5m2S5noZPzpGrijdvbXFOVpXlJf1L3k0" +
        "33KUdH2a9x9P0q0K9KNalKNSlNaxnB7yku1Ncxw/lmkz4vPb22orqqU7sUVjliO72/H9tnjm3bIlhRwpZlw22p21elVjTuo047sa" +
        "sZPRT0XDeT049U+4/W2A5hrYnla4w25qOpPDKqhTlJ6tUpLWK9jUl4aHB2+ZysqGC/yata0K15c1ITuIxevmacXvJS7G2lw7Ezm7" +
        "Acu3GE5WucTuacoSxOsp0otaPzUVpF+1uTXdoRWI/Ffk8uq3PbJbsxE6z1uaOTfv26ftzfB51nKP8lds8rizXm4xvqF1FR5aVN1y" +
        "Xt1l7z1rbfZRudnWINpOVtUpVo92k0vokzyTN1Z5v2zO3svThK+o2kXHk1T0Un80vces7b7+Nls8v4y9a7q0qEfbNSfzRZ4x7cmX" +
        "y6sziHP+K4Vv+ptXfz2/L3/X6vmM7rsWy9LM+1LLeHKDlTV7C5q9nm6X3yWv7OntOlN8dT6d8jnJEpVcWzpc0vQS+59m2ub1Uqsl" +
        "/kj+0ai87Ru+oVjq+o1yBCmIuAQoAAEAfL/lp4qt3K2Exlx1uLqa9kIR+mR9QHxN5WWPLFtq07GEt6GFWVG2enSctakvrx9xbije" +
        "zzbueMFIUyVIQoYDmBqAGgAYABAAOI1AAagAQAAAUA3QpCgBoAA0IAAAASk/Vl4M+w8sv/0zhP8AgqH+nE+PZ+q/Bn2Dln/lrCf8" +
        "FQ/04m14X61nzn/UX9DB75+0P0Gfg5szVaZWw91qulW5qJqhQ14zfa+yK6s3ZozLaZZsHcV2p1paqjRT41H9iXVnhuM4reY3f1L2" +
        "9qupVm/ZFdEl0SOu4dw+c889/V+7juBcFnV2jLm6Y4+v9vOXGxbE7vGb6re3tV1a1V6t9EuiS6JdEfnSRyJI1SR1VYisbR3PpmOI" +
        "rEVrG0Q480amciUTTOJ6ZVZawXQhL2xqP0UjWZ1VxRj3HJ8Tvzai3s6LqdzXUmoQlN8ktT8icnOTk+bepzsRqbsVTT9bi/A4Bx/F" +
        "M3Nk9HHgz9PXau4do2aZnjlLOVjiFaW7azbt7h9lOfBv2PR+w6uDW0tNbRaPB61OnpqcNsGTutExPxfT+17JU845YVazgqmI2Dde" +
        "3UfxsWvSgvFJNd6XadJ2MbT7PDrF5cx+6haUqDbtLis92KTerpyfTR6ta966I3bJ9sFpRw+GB5mu42/waKjbXlTXdlBcoTfRro+q" +
        "4c1x8+2pYvg2N5yvL3AVH4JOMFKpCO7GtUS9KaXfw49dNepssuasbZ8c9fGHz3hnBs96ZeCa+kzjj81bx4dfCe7rv3e9s2t4ng2L" +
        "53u7rA5U6lvKEFVq0lpCrW470l29OPVpnXLXHcVsbZ2trid9b0HzpUricI+5PQ4LJoa615tabebvtNo6YMFNP60ViI69e5tt60ad" +
        "1SrVoefjGpGc4Sf9Yk02m+/ke+Zq264HRy5KOW51amI16e5ThKi4K01Wmr14Nx6Ja8dOh8/GdOW5UjPRSUWnuvk+PIsxZ7Y4mK+L" +
        "C4lwTTcQvjyaiJnk6xG/Sff8ntuwnIdzRqSzbiNOUfOQcLKNT1mpetVfiuC7dW+w/L8oLNEb/FbTL9vUUqdhrWuNH+NkuEfZH6x+" +
        "7jflAYVDL+mBW1xHE6kFGNOtS0p2z0568padEufDkeHxje4xiCglXvb27q6JRTnUrVJPoubbbMjNlpTFGLHO/nLneD8M1mr4lbin" +
        "EKcnL0pXy8PlHX3zO7m5TyxiOc8w2OAYTT85eXtVU4a+rBc5Tl2RitW/A/obkvK1hkjLGHZew2OltY0VTUmuNSXOU33yk234nm2w" +
        "DYvT2ZYTLE8WhCpmO/ppVmuKtKfPzMX1fJya5tJclx9d3jU3nmd7HRu3i7xp3i7545Xrdu14BGreLvkcqd2wpr3iqRGxuxubila2" +
        "9SvXmoUqUXOcnyjFLVv3H83c5ZhnmzNmMY9Ub1xC7q3CT6Rcnur2R0XsPs/yl86fyS2XX9GjV3LzGGsPoaPilNN1JeyCl+0j4X+Y" +
        "uwx4vF5BqAXK14EBdQIXUABqCaFAgKQAUgAoA1AgAAAAJAXQBCAAACoaACAAJeq/Bn1bDMNnlzJmFXFy96pKyoqlRT9KpLzcfm7W" +
        "fKTWqa7mepV8RucToWs7mo5eat6dKmukIqKSSR0nZvR/iM1ubujbdyXarh1dZGGLz+WJmZ9vcmN4veY5fVLy8qb1SXBJerBdIpdE" +
        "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" +
        "AH//2Q=="
