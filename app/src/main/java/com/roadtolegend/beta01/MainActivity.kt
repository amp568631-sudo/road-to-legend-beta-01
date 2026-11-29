package com.roadtolegend.beta01

import android.app.Activity
import android.os.Bundle
import android.view.View
import android.view.MotionEvent
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Color
import android.graphics.RectF
import android.graphics.Typeface
import kotlin.math.*

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.decorView.systemUiVisibility =
            (View.SYSTEM_UI_FLAG_FULLSCREEN or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                    or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                    or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN)
        setContentView(GameView(this))
    }
}

private class GameView(context: android.content.Context) : View(context) {
    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private var playerX = 0.28f
    private var playerY = 0.58f
    private var attackerX = 0.68f
    private var attackerY = 0.42f
    private var ballX = attackerX
    private var ballY = attackerY
    private var stamina = 100f
    private var score = 0
    private var seconds = 90
    private var last = System.currentTimeMillis()
    private var actionText = "JAGA JARAK DAN TUTUP RUANG"
    private var mode = "JOCKEY"
    private var dragging = false
    private var dragX = 0f
    private var dragY = 0f
    private var gameOver = false

    private fun color(c: Int) { p.color = c; p.style = Paint.Style.FILL }
    private fun text(c: Canvas, s: String, x: Float, y: Float, size: Float, col: Int, bold: Boolean = true) {
        color(col); p.textSize = size; p.typeface = if (bold) Typeface.create("sans-serif", Typeface.BOLD) else Typeface.DEFAULT
        c.drawText(s, x, y, p)
    }
    private fun circle(c: Canvas, x: Float, y: Float, r: Float, col: Int) {
        color(col); c.drawCircle(x, y, r, p)
    }
    private fun rect(c: Canvas, l: Float, t: Float, r: Float, b: Float, col: Int, radius: Float = 0f) {
        color(col); c.drawRoundRect(RectF(l,t,r,b), radius, radius, p)
    }

    override fun onDraw(c: Canvas) {
        super.onDraw(c)
        val w = width.toFloat(); val h = height.toFloat()
        val scale = min(w / 900f, h / 500f)
        c.save()
        c.translate((w - 900f*scale)/2f, (h - 500f*scale)/2f)
        c.scale(scale, scale)

        // stadium / pitch
        rect(c,0f,0f,900f,500f,Color.rgb(7,20,16))
        rect(c,28f,20f,872f,480f,Color.rgb(19,91,48),8f)
        for (i in 0..5) rect(c,28f+i*140f,20f,98f+i*140f,480f, if(i%2==0) Color.rgb(22,103,53) else Color.rgb(18,94,48))
        color(Color.WHITE); p.style=Paint.Style.STROKE; p.strokeWidth=2f
        c.drawRect(28f,20f,872f,480f,p); c.drawLine(450f,20f,450f,480f,p); c.drawCircle(450f,250f,58f,p)
        c.drawRect(28f,145f,145f,355f,p); c.drawRect(755f,145f,872f,355f,p)
        c.drawRect(0f,185f,28f,315f,p); c.drawRect(872f,185f,900f,315f,p)
        p.style=Paint.Style.FILL

        // scoreboard
        rect(c,315f,26f,585f,78f,Color.rgb(5,16,15),12f)
        text(c,"ROAD TO LEGEND  •  BETA 0.1",333f,48f,15f,Color.rgb(245,202,74))
        text(c,"DEFEND TRAINING",382f,68f,13f,Color.WHITE,false)
        text(c,"0  -  0",420f,108f,24f,Color.WHITE)
        text(c,"90'",535f,108f,18f,Color.WHITE)

        // attacker and ball
        circle(c, attackerX*900f, attackerY*500f, 13f, Color.rgb(230,76,66))
        circle(c, ballX*900f, ballY*500f, 5f, Color.WHITE)
        // player
        circle(c, playerX*900f, playerY*500f, 15f, Color.rgb(66,160,255))
        circle(c, playerX*900f-4f, playerY*500f-3f, 4f, Color.WHITE)
        text(c,"DEVZZ",playerX*900f-22f,playerY*500f-23f,11f,Color.WHITE)

        // HUD
        rect(c,36f,34f,230f,91f,Color.argb(210,4,18,14),10f)
        text(c,"STAMINA",50f,57f,13f,Color.WHITE)
        rect(c,50f,67f,210f,78f,Color.DKGRAY,5f)
        rect(c,50f,67f,50f+160f*stamina/100f,78f,stamina>25?Color.rgb(76,205,117):Color.RED,5f)
        text(c,actionText,250f,452f,16f,Color.WHITE)

        // controls
        drawButton(c,52f,390f,172f,466f,"GERAK",Color.rgb(26,48,63))
        drawButton(c,670f,380f,778f,458f,"JOCKEY",if(mode=="JOCKEY") Color.rgb(26,111,77) else Color.rgb(35,55,47))
        drawButton(c,786f,380f,884f,458f,"TEKEL",Color.rgb(146,92,30))
        drawButton(c,670f,290f,778f,368f,"SLIDE",Color.rgb(133,54,48))
        drawButton(c,786f,290f,884f,368f,"INTERCEPT",Color.rgb(43,88,145))
        if (gameOver) {
            rect(c,245f,170f,655f,330f,Color.argb(235,3,15,12),18f)
            text(c,"SESI LATIHAN SELESAI",300f,220f,25f,Color.WHITE)
            text(c,"Tekan layar untuk mengulang",315f,265f,18f,Color.rgb(245,202,74),false)
        }
        c.restore()
    }

    private fun drawButton(c: Canvas,l:Float,t:Float,r:Float,b:Float,label:String,col:Int) {
        rect(c,l,t,r,b,col,13f); color(Color.argb(120,255,255,255)); p.style=Paint.Style.STROKE; p.strokeWidth=2f
        c.drawRoundRect(RectF(l,t,r,b),13f,13f,p); p.style=Paint.Style.FILL
        p.textSize=13f; p.typeface=Typeface.DEFAULT_BOLD
        val tw=p.measureText(label); color(Color.WHITE); c.drawText(label,(l+r-tw)/2f,(t+b)/2f+5f,p)
    }

    override fun onTouchEvent(e: MotionEvent): Boolean {
        val scale = min(width/900f, height/500f)
        val ox=(width-900f*scale)/2f; val oy=(height-500f*scale)/2f
        val x=(e.x-ox)/scale; val y=(e.y-oy)/scale
        when(e.action) {
            MotionEvent.ACTION_DOWN, MotionEvent.ACTION_MOVE -> {
                if (gameOver) { reset(); return true }
                if (x<230f && y>370f) {
                    dragging=true
                    val dx=(x-112f)/60f; val dy=(y-428f)/38f
                    playerX=(playerX+dx*0.025f).coerceIn(0.08f,0.92f)
                    playerY=(playerY+dy*0.025f).coerceIn(0.10f,0.90f)
                    stamina=(stamina-0.12f).coerceAtLeast(0f)
                }
                if (e.action==MotionEvent.ACTION_DOWN) {
                    if (x in 670f..778f && y in 380f..458f) { mode="JOCKEY"; actionText="JOCKEY: PERTAHANKAN POSISI" }
                    if (x in 786f..884f && y in 380f..458f) tackle(false)
                    if (x in 670f..778f && y in 290f..368f) tackle(true)
                    if (x in 786f..884f && y in 290f..368f) intercept()
                }
                invalidate(); return true
            }
            MotionEvent.ACTION_UP -> { dragging=false; return true }
        }
        return true
    }

    private fun distance(): Float = hypot(playerX-attackerX, playerY-attackerY)
    private fun tackle(slide:Boolean) {
        val d=distance()
        val chance=if(slide) 0.72f else 0.62f
        if(d < (if(slide) 0.19f else 0.14f) && stamina>8f && Math.random()<chance) {
            actionText=if(slide) "SLIDING TACKLE BERHASIL!" else "STANDING TACKLE BERHASIL!"
            ballX=playerX; ballY=playerY; attackerX=0.78f; attackerY=0.24f
            stamina=(stamina-if(slide) 18f else 10f).coerceAtLeast(0f)
        } else {
            actionText=if(d>0.2f) "TERLALU JAUH! TUTUP RUANG DULU" else "TEKEL GAGAL — LAWAN MASIH KUASAI BOLA"
            stamina=(stamina-if(slide) 22f else 12f).coerceAtLeast(0f)
        }
    }
    private fun intercept() {
        val d=distance()
        if(d<0.25f && Math.random()<0.78f) {
            actionText="INTERCEPTION BERHASIL! BOLA DIREBUT"
            ballX=playerX; ballY=playerY
            attackerX=0.75f; attackerY=0.3f
        } else actionText="INTERSEPSI GAGAL — BACA ARAH UMPAN"
        stamina=(stamina-6f).coerceAtLeast(0f)
    }
    private fun reset() {
        playerX=0.28f; playerY=0.58f; attackerX=0.68f; attackerY=0.42f
        ballX=attackerX; ballY=attackerY; stamina=100f; actionText="JAGA JARAK DAN TUTUP RUANG"
        gameOver=false; invalidate()
    }
}
