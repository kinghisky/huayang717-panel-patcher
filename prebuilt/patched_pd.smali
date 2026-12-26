.class public Lpd;
.super Landroid/app/Activity;
.source "BaseNativeActivity.java"

# interfaces
.implements Landroid/view/SurfaceHolder$Callback2;
.implements Lxp$c;


# annotations
.annotation system Ldalvik/annotation/MemberClasses;
    value = {
        Lpd$d;,
        Lpd$g;,
        Lpd$e;,
        Lpd$f;
    }
.end annotation


# static fields
.field public static w:Lpd$f;


# instance fields
.field public b:Lhq;

.field public c:Landroid/view/View;

.field public d:Lcom/autonavi/amapauto/MapSurfaceView;

.field public e:J

.field public f:I

.field public g:I

.field public h:I

.field public i:I

.field public j:Z

.field public k:Lpd$e;

.field public l:Landroid/view/SurfaceView;

.field public m:Lpd$d;

.field public n:Lpd$g;

.field public o:Z

.field public p:Z

.field public q:Z

.field public r:Lyp;

.field public s:Landroid/os/Handler;

.field public t:Z

.field public u:Ljava/lang/String;

.field public v:Ljava/lang/String;


# direct methods
.method public constructor <init>()V
    .registers 3

    .line 1
    invoke-direct {p0}, Landroid/app/Activity;-><init>()V

    const/4 v0, 0x0

    .line 2
    iput v0, p0, Lpd;->i:I

    .line 3
    iput-boolean v0, p0, Lpd;->j:Z

    .line 4
    new-instance v1, Lpd$d;

    invoke-direct {v1, p0}, Lpd$d;-><init>(Lpd;)V

    iput-object v1, p0, Lpd;->m:Lpd$d;

    .line 5
    iput-boolean v0, p0, Lpd;->o:Z

    .line 6
    iput-boolean v0, p0, Lpd;->p:Z

    .line 7
    iput-boolean v0, p0, Lpd;->q:Z

    .line 8
    iput-boolean v0, p0, Lpd;->t:Z

    const-string v0, "init_loading"

    .line 9
    iput-object v0, p0, Lpd;->u:Ljava/lang/String;

    const-string v0, "action_hcp3_al_internal_nav_state"

    .line 10
    iput-object v0, p0, Lpd;->v:Ljava/lang/String;

    return-void
.end method

.method public static synthetic a(Lpd;)I
    .registers 1

    .line 1
    iget p0, p0, Lpd;->g:I

    return p0
.end method

.method public static synthetic a(Lpd;I)I
    .registers 2

    .line 2
    iput p1, p0, Lpd;->g:I

    return p1
.end method

.method public static synthetic a(Lpd;J)J
    .registers 3

    .line 3
    iput-wide p1, p0, Lpd;->e:J

    return-wide p1
.end method

.method public static synthetic b(Lpd;)I
    .registers 1

    .line 1
    iget p0, p0, Lpd;->h:I

    return p0
.end method

.method public static synthetic b(Lpd;I)I
    .registers 2

    .line 2
    iput p1, p0, Lpd;->h:I

    return p1
.end method

.method public static synthetic c(Lpd;I)I
    .registers 2

    .line 2
    iput p1, p0, Lpd;->f:I

    return p1
.end method

.method public static synthetic c(Lpd;)J
    .registers 3

    .line 1
    iget-wide v0, p0, Lpd;->e:J

    return-wide v0
.end method

.method public static synthetic d(Lpd;)I
    .registers 1

    .line 1
    iget p0, p0, Lpd;->f:I

    return p0
.end method

.method public static synthetic d(Lpd;I)V
    .registers 2

    .line 2
    invoke-virtual {p0, p1}, Lpd;->b(I)V

    return-void
.end method

.method public static synthetic e(Lpd;)I
    .registers 3

    .line 1
    iget v0, p0, Lpd;->f:I

    add-int/lit8 v1, v0, 0x1

    iput v1, p0, Lpd;->f:I

    return v0
.end method

.method public static synthetic f(Lpd;)Landroid/view/View;
    .registers 1

    .line 1
    iget-object p0, p0, Lpd;->c:Landroid/view/View;

    return-object p0
.end method

.method public static synthetic g(Lpd;)Lcom/autonavi/amapauto/MapSurfaceView;
    .registers 1

    .line 1
    iget-object p0, p0, Lpd;->d:Lcom/autonavi/amapauto/MapSurfaceView;

    return-object p0
.end method


# virtual methods
.method public final a()V
    .registers 12

    const-string v0, "Activity"

    const-string v1, "DestroyNativeResource"

    .line 38
    invoke-static {v0, v1}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I

    const-string v1, "BaseNativeActivity DestroyNativeResource"

    .line 39
    invoke-static {v1}, Lcom/autonavi/amapauto/Debug/AutoSysTrace;->BeginSection(Ljava/lang/String;)V

    .line 40
    invoke-static {}, Lmk0;->a()I

    move-result v2

    int-to-long v2, v2

    const-wide/16 v4, 0x1

    cmp-long v2, v2, v4

    const/4 v3, 0x0

    if-nez v2, :cond_28

    new-array v2, v3, [Ljava/lang/Object;

    const-string v3, "DestroyNativeResource is Ok"

    const-string v4, "Float"

    .line 41
    invoke-static {v4, v3, v2}, Lt80;->a(Ljava/lang/String;Ljava/lang/String;[Ljava/lang/Object;)V

    .line 42
    invoke-static {v0, v3}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I

    .line 43
    invoke-static {v1}, Lcom/autonavi/amapauto/Debug/AutoSysTrace;->EndSection(Ljava/lang/String;)V

    return-void

    .line 44
    :cond_28
    invoke-static {}, Lxd;->z()Lxd;

    move-result-object v2

    invoke-virtual {v2, v3}, Lxd;->b(Z)V

    .line 45
    invoke-static {}, Lxd;->z()Lxd;

    move-result-object v2

    const/4 v4, 0x1

    invoke-virtual {v2, v4}, Lxd;->c(Z)V

    .line 46
    invoke-static {}, Lxd;->z()Lxd;

    move-result-object v2

    invoke-virtual {v2}, Lxd;->y()V

    .line 47
    iget-object v2, p0, Lpd;->c:Landroid/view/View;

    const/4 v5, 0x0

    if-eqz v2, :cond_4c

    .line 48
    iget-object v6, p0, Lpd;->k:Lpd$e;

    invoke-virtual {v2, v6}, Landroid/view/View;->removeCallbacks(Ljava/lang/Runnable;)Z

    .line 49
    iput-object v5, p0, Lpd;->c:Landroid/view/View;

    .line 50
    iput-object v5, p0, Lpd;->k:Lpd$e;

    .line 51
    :cond_4c
    invoke-static {}, Lxd;->z()Lxd;

    move-result-object v2

    invoke-virtual {v2}, Lxd;->m()Lca0;

    move-result-object v2

    if-eqz v2, :cond_61

    .line 52
    invoke-static {}, Lxd;->z()Lxd;

    move-result-object v2

    invoke-virtual {v2}, Lxd;->m()Lca0;

    move-result-object v2

    invoke-interface {v2}, Lca0;->a()V

    .line 53
    :cond_61
    iget-object v2, p0, Lpd;->b:Lhq;

    if-eqz v2, :cond_6a

    .line 54
    invoke-static {v2}, Lcom/autonavi/amapauto/jni/GAdaAndroid;->removeNaviStatusChangeListener(Lhq;)V

    .line 55
    iput-object v5, p0, Lpd;->b:Lhq;

    .line 56
    :cond_6a
    invoke-static {}, Lup;->h()Lup;

    move-result-object v2

    invoke-virtual {v2}, Lup;->b()V

    const-string v2, "start wait Destroy complete"

    .line 57
    invoke-static {v0, v2}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I

    move v2, v3

    .line 58
    :cond_77
    :goto_77
    invoke-static {}, Lxd;->z()Lxd;

    move-result-object v6

    invoke-virtual {v6}, Lxd;->s()Z

    move-result v6

    const-string v7, "BaseNativeActivity"

    if-eqz v6, :cond_f5

    .line 59
    invoke-static {}, Lxd;->z()Lxd;

    move-result-object v6

    invoke-virtual {v6}, Lxd;->s()Z

    move-result v6

    if-nez v6, :cond_8e

    goto :goto_f5

    :cond_8e
    const-wide/16 v8, 0x64

    .line 60
    :try_start_90
    invoke-static {v8, v9}, Ljava/lang/Thread;->sleep(J)V
    :try_end_93
    .catch Ljava/lang/InterruptedException; {:try_start_90 .. :try_end_93} :catch_93

    :catch_93
    add-int/2addr v2, v4

    const/16 v6, 0x12c

    if-le v2, v6, :cond_b1

    .line 61
    invoke-static {}, Lcom/autonavi/amapauto/framework/AutoLoader;->i()Lcom/autonavi/amapauto/framework/AutoLoader;

    move-result-object v6

    invoke-virtual {v6}, Lcom/autonavi/amapauto/framework/AutoLoader;->h()V

    const-string v6, "System.exit, DestroyNativeResource"

    .line 62
    invoke-static {v0, v6}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I

    new-array v6, v3, [Ljava/lang/Object;

    const-string v8, "Call System.exit"

    .line 63
    invoke-static {v7, v8, v6}, Lt80;->a(Ljava/lang/String;Ljava/lang/String;[Ljava/lang/Object;)V

    const/16 v6, 0x78

    .line 64
    invoke-static {v6}, Ljava/lang/System;->exit(I)V

    goto :goto_77

    :cond_b1
    const/16 v6, 0x32

    if-ne v2, v6, :cond_77

    .line 65
    invoke-static {}, Ljava/lang/Thread;->getAllStackTraces()Ljava/util/Map;

    move-result-object v6

    .line 66
    invoke-interface {v6}, Ljava/util/Map;->entrySet()Ljava/util/Set;

    move-result-object v6

    invoke-interface {v6}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    move-result-object v6

    :cond_c1
    invoke-interface {v6}, Ljava/util/Iterator;->hasNext()Z

    move-result v7

    if-eqz v7, :cond_77

    invoke-interface {v6}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v7

    check-cast v7, Ljava/util/Map$Entry;

    .line 67
    invoke-interface {v7}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    move-result-object v8

    check-cast v8, Ljava/lang/Thread;

    invoke-virtual {v8}, Ljava/lang/Thread;->getName()Ljava/lang/String;

    move-result-object v8

    const-string v9, "AutoMainThread"

    invoke-virtual {v8, v9}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v8

    if-eqz v8, :cond_c1

    .line 68
    invoke-interface {v7}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    move-result-object v7

    check-cast v7, [Ljava/lang/StackTraceElement;

    array-length v8, v7

    move v9, v3

    :goto_e7
    if-ge v9, v8, :cond_c1

    aget-object v10, v7, v9

    .line 69
    invoke-virtual {v10}, Ljava/lang/StackTraceElement;->toString()Ljava/lang/String;

    move-result-object v10

    invoke-static {v0, v10}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I

    add-int/lit8 v9, v9, 0x1

    goto :goto_e7

    :cond_f5
    :goto_f5
    const-string v2, "end wait Destroy complete"

    .line 70
    invoke-static {v0, v2}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I

    .line 71
    new-instance v0, Ljava/lang/StringBuilder;

    invoke-direct {v0}, Ljava/lang/StringBuilder;-><init>()V

    const-string v2, "DestroyNativeResource End TaskId :"

    invoke-virtual {v0, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {p0}, Landroid/app/Activity;->getTaskId()I

    move-result v2

    invoke-virtual {v0, v2}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v0

    new-array v2, v3, [Ljava/lang/Object;

    invoke-static {v7, v0, v2}, Lt80;->a(Ljava/lang/String;Ljava/lang/String;[Ljava/lang/Object;)V

    .line 72
    iput v3, p0, Lpd;->i:I

    .line 73
    iput-boolean v3, p0, Lpd;->j:Z

    .line 74
    iget-object v0, p0, Lpd;->l:Landroid/view/SurfaceView;

    if-eqz v0, :cond_121

    .line 75
    invoke-virtual {v0, v5}, Landroid/view/SurfaceView;->setOnTouchListener(Landroid/view/View$OnTouchListener;)V

    .line 76
    iput-object v5, p0, Lpd;->n:Lpd$g;

    .line 77
    :cond_121
    iget-object v0, p0, Lpd;->d:Lcom/autonavi/amapauto/MapSurfaceView;

    if-eqz v0, :cond_12e

    .line 78
    invoke-static {}, Lxd;->z()Lxd;

    move-result-object v0

    iget-object v2, p0, Lpd;->d:Lcom/autonavi/amapauto/MapSurfaceView;

    invoke-virtual {v0, v2}, Lxd;->b(Landroid/view/View;)V

    .line 79
    :cond_12e
    invoke-static {v1}, Lcom/autonavi/amapauto/Debug/AutoSysTrace;->EndSection(Ljava/lang/String;)V

    return-void
.end method

.method public a(I)V
    .registers 3

    .line 4
    sget-object v0, Lpd;->w:Lpd$f;

    if-eqz v0, :cond_7

    .line 5
    invoke-virtual {v0, p1}, Landroid/os/Handler;->sendEmptyMessage(I)Z

    :cond_7
    return-void
.end method

.method public a(Landroid/os/Bundle;)V
    .registers 8

    const/16 p1, 0x12

    .line 6
    invoke-static {p1}, Lkk0;->c(I)V

    const-string p1, "BaseNativeActivity init"

    .line 7
    invoke-static {p1}, Lcom/autonavi/amapauto/Debug/AutoSysTrace;->BeginSection(Ljava/lang/String;)V

    .line 8
    iget-boolean v0, p0, Lpd;->j:Z

    const-string v1, "Activity"

    if-eqz v0, :cond_1c

    const-string v0, "mIsInitViewReady"

    .line 9
    invoke-static {v1, v0}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I

    .line 10
    invoke-virtual {p0}, Lpd;->d()V

    .line 11
    invoke-static {p1}, Lcom/autonavi/amapauto/Debug/AutoSysTrace;->EndSection(Ljava/lang/String;)V

    return-void

    .line 12
    :cond_1c
    invoke-static {}, Lcom/autonavi/amapauto/framework/AutoLoader;->i()Lcom/autonavi/amapauto/framework/AutoLoader;

    move-result-object v0

    const/4 v2, 0x1

    const-string v3, "Activity init Begin"

    invoke-virtual {v0, v3, v2}, Lcom/autonavi/amapauto/framework/AutoLoader;->a(Ljava/lang/String;Z)V

    .line 13
    invoke-static {}, Lco;->c()Lco;

    move-result-object v0

    invoke-virtual {v0}, Lco;->initCarSpeed()V

    .line 14
    iput-boolean v2, p0, Lpd;->j:Z

    .line 15
    invoke-static {}, Lup;->h()Lup;

    move-result-object v0

    invoke-virtual {v0}, Lup;->c()V

    .line 16
    invoke-static {}, Lxd;->z()Lxd;

    move-result-object v0

    invoke-virtual {v0, p0}, Lxd;->a(Landroid/app/Activity;)V

    const/4 v0, 0x0

    new-array v3, v0, [Ljava/lang/Object;

    const-string v4, "init"

    const-string v5, "BaseNativeActivity"

    .line 17
    invoke-static {v5, v4, v3}, Lt80;->a(Ljava/lang/String;Ljava/lang/String;[Ljava/lang/Object;)V

    .line 18
    invoke-static {v1, v4}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I

    const-string v1, "BaseNativeActivity init begin"

    .line 19
    invoke-static {v1}, Lcom/autonavi/amapauto/Hook;->a(Ljava/lang/String;)V

    .line 20
    new-instance v1, Lpd$e;

    const/4 v3, 0x0

    invoke-direct {v1, p0, v3}, Lpd$e;-><init>(Lpd;Lpd$a;)V

    iput-object v1, p0, Lpd;->k:Lpd$e;

    .line 21
    invoke-static {}, Ljp;->i()Ljp;

    move-result-object v1

    sget-object v3, Ljp;->z:Ljava/lang/String;

    invoke-virtual {v1, v3, v2}, Ljp;->a(Ljava/lang/String;Z)Z

    move-result v1

    new-array v3, v2, [Ljava/lang/Object;

    .line 22
    invoke-static {v1}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    move-result-object v4

    aput-object v4, v3, v0

    const-string v0, "isNeedScreenCapture:{?}"

    invoke-static {v5, v0, v3}, Lt80;->a(Ljava/lang/String;Ljava/lang/String;[Ljava/lang/Object;)V

    if-nez v1, :cond_79

    .line 23
    invoke-virtual {p0}, Landroid/app/Activity;->getWindow()Landroid/view/Window;

    move-result-object v0

    const/16 v1, 0x2000

    invoke-virtual {v0, v1}, Landroid/view/Window;->addFlags(I)V

    .line 24
    :cond_79
    invoke-virtual {p0}, Landroid/app/Activity;->getWindow()Landroid/view/Window;

    move-result-object v0

    const/16 v1, 0x20

    invoke-virtual {v0, v1}, Landroid/view/Window;->setSoftInputMode(I)V

    .line 25
    invoke-virtual {p0, v2}, Lpd;->a(Z)V

    .line 26
    invoke-virtual {p0}, Lpd;->e()V

    .line 27
    invoke-virtual {p0}, Lpd;->g()V

    .line 28
    invoke-static {p0}, Lba0;->b(Landroid/content/Context;)Lba0;

    move-result-object v0

    invoke-virtual {v0, p0}, Lba0;->a(Landroid/app/Activity;)V

    const-string v0, "BaseNativeActivity initView end"

    .line 29
    invoke-static {v0}, Lcom/autonavi/amapauto/Hook;->a(Ljava/lang/String;)V

    .line 30
    invoke-static {}, Lcom/autonavi/amapauto/framework/AutoLoader;->i()Lcom/autonavi/amapauto/framework/AutoLoader;

    move-result-object v0

    const-string v1, "Activity init End"

    invoke-virtual {v0, v1, v2}, Lcom/autonavi/amapauto/framework/AutoLoader;->a(Ljava/lang/String;Z)V

    .line 31
    invoke-static {p1}, Lcom/autonavi/amapauto/Debug/AutoSysTrace;->EndSection(Ljava/lang/String;)V

    return-void
.end method

.method public final a(Z)V
    .registers 3

    const/16 v0, 0x80

    if-eqz p1, :cond_c

    .line 80
    invoke-virtual {p0}, Landroid/app/Activity;->getWindow()Landroid/view/Window;

    move-result-object p1

    invoke-virtual {p1, v0}, Landroid/view/Window;->addFlags(I)V

    goto :goto_13

    .line 81
    :cond_c
    invoke-virtual {p0}, Landroid/app/Activity;->getWindow()Landroid/view/Window;

    move-result-object p1

    invoke-virtual {p1, v0}, Landroid/view/Window;->clearFlags(I)V

    :goto_13
    return-void
.end method

.method public a(Landroid/view/MotionEvent;)Z
    .registers 9

    const/4 v0, 0x0

    new-array v1, v0, [Ljava/lang/Object;

    const-string v2, "Activity"

    const-string v3, "onMultiTouchEvent excute multiFingerEnable "

    .line 32
    invoke-static {v2, v3, v1}, Lt80;->a(Ljava/lang/String;Ljava/lang/String;[Ljava/lang/Object;)V

    .line 33
    invoke-static {}, Lco;->c()Lco;

    move-result-object v1

    invoke-virtual {v1, p1}, Lco;->multiFingerEnable(Landroid/view/MotionEvent;)I

    move-result p1

    .line 34
    new-instance v1, Lgx;

    const/4 v3, 0x3

    invoke-direct {v1, v3}, Lgx;-><init>(I)V

    const/4 v3, 0x2

    const/4 v4, 0x1

    if-eq p1, v4, :cond_24

    if-eq p1, v3, :cond_21

    const/4 v5, -0x1

    move v6, v0

    goto :goto_26

    :cond_21
    move v5, v0

    move v6, v4

    goto :goto_26

    :cond_24
    move v5, v4

    move v6, v5

    :goto_26
    new-array v3, v3, [Ljava/lang/Object;

    .line 35
    invoke-static {p1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object p1

    aput-object p1, v3, v0

    invoke-static {v5}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object p1

    aput-object p1, v3, v4

    const-string p1, "onMultiTouchEvent excute multiFingerEnable muliFinger:{?}, opreateType:{?}"

    invoke-static {v2, p1, v3}, Lt80;->a(Ljava/lang/String;Ljava/lang/String;[Ljava/lang/Object;)V

    if-eqz v6, :cond_45

    .line 36
    invoke-virtual {v1, v5}, Lgx;->a(I)V

    .line 37
    invoke-static {}, Lyt;->e()Lyt;

    move-result-object p1

    invoke-virtual {p1, v1}, Lyt;->a(Lyv;)V

    :cond_45
    return v6
.end method

.method public final b(I)V
    .registers 5

    const/4 v0, 0x1

    new-array v0, v0, [Ljava/lang/Object;

    .line 7
    invoke-static {p1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v1

    const/4 v2, 0x0

    aput-object v1, v0, v2

    const-string v1, "Activity"

    const-string v2, "sendInitLoadingEvent progress:{?}"

    invoke-static {v1, v2, v0}, Lt80;->a(Ljava/lang/String;Ljava/lang/String;[Ljava/lang/Object;)V

    .line 8
    new-instance v0, Landroid/content/Intent;

    iget-object v1, p0, Lpd;->v:Ljava/lang/String;

    invoke-direct {v0, v1}, Landroid/content/Intent;-><init>(Ljava/lang/String;)V

    .line 9
    iget-object v1, p0, Lpd;->u:Ljava/lang/String;

    invoke-virtual {v0, v1, p1}, Landroid/content/Intent;->putExtra(Ljava/lang/String;I)Landroid/content/Intent;

    .line 10
    invoke-static {}, Lxd;->z()Lxd;

    move-result-object p1

    invoke-virtual {p1}, Lxd;->e()Landroid/content/Context;

    move-result-object p1

    invoke-static {p1}, Lzb;->a(Landroid/content/Context;)Lzb;

    move-result-object p1

    invoke-virtual {p1, v0}, Lzb;->a(Landroid/content/Intent;)Z

    return-void
.end method

.method public final b()Z
    .registers 9

    .line 3
    invoke-static {}, Ljp;->i()Ljp;

    move-result-object v0

    sget-object v1, Ljp;->v:Ljava/lang/String;

    const/4 v2, 0x0

    invoke-virtual {v0, v1, v2}, Ljp;->a(Ljava/lang/String;Z)Z

    move-result v0

    const/16 v1, 0x3f2

    .line 4
    invoke-static {v1}, Lcom/autonavi/amapauto/jni/config/AndroidAdapterConfiger;->nativeGetBooleanValue(I)Z

    move-result v1

    .line 5
    invoke-static {}, Lhp;->e()Lhp;

    move-result-object v3

    invoke-virtual {v3}, Lhp;->b()Z

    move-result v3

    const/4 v4, 0x3

    new-array v4, v4, [Ljava/lang/Object;

    .line 6
    invoke-static {v0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    move-result-object v5

    aput-object v5, v4, v2

    invoke-static {v1}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    move-result-object v5

    const/4 v6, 0x1

    aput-object v5, v4, v6

    invoke-static {v3}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    move-result-object v5

    const/4 v7, 0x2

    aput-object v5, v4, v7

    const-string v5, "BaseNativeActivity"

    const-string v7, "checkInterceptVoloumKeyEvent isInterceptVoloumekey:{?} isAudioSync:{?} isForgeroud:{?}"

    invoke-static {v5, v7, v4}, Lt80;->a(Ljava/lang/String;Ljava/lang/String;[Ljava/lang/Object;)V

    if-eqz v0, :cond_3e

    if-eqz v1, :cond_3e

    if-eqz v3, :cond_3e

    move v2, v6

    :cond_3e
    return v2
.end method

.method public c()V
    .registers 5

    const-string v0, "ACTIVITY_RESUME_MANUAL"

    const-string v1, "Activity"

    .line 3
    invoke-static {v1, v0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I

    const/4 v2, 0x0

    new-array v2, v2, [Ljava/lang/Object;

    .line 4
    invoke-static {v1, v0, v2}, Lt80;->a(Ljava/lang/String;Ljava/lang/String;[Ljava/lang/Object;)V

    .line 5
    iget-boolean v0, p0, Lpd;->q:Z

    if-eqz v0, :cond_19

    .line 6
    invoke-static {}, Lup;->h()Lup;

    move-result-object v0

    invoke-virtual {v0}, Lup;->d()V

    goto :goto_28

    .line 7
    :cond_19
    sget-object v0, Lpd;->w:Lpd$f;

    if-eqz v0, :cond_28

    const/4 v1, 0x1

    .line 8
    invoke-virtual {v0, v1}, Landroid/os/Handler;->removeMessages(I)V

    .line 9
    sget-object v0, Lpd;->w:Lpd$f;

    const-wide/16 v2, 0x7d0

    invoke-virtual {v0, v1, v2, v3}, Landroid/os/Handler;->sendEmptyMessageDelayed(IJ)Z

    :cond_28
    :goto_28
    return-void
.end method

.method public d()V
    .registers 7

    const-string v0, "mCover is null"

    const/16 v1, 0x13

    .line 3
    invoke-static {v1}, Lkk0;->c(I)V

    const-string v1, "BaseNativeActivity hideCover"

    .line 4
    invoke-static {v1}, Lcom/autonavi/amapauto/Debug/AutoSysTrace;->BeginSection(Ljava/lang/String;)V

    const-string v2, "hideCover begin"

    .line 5
    invoke-static {v2}, Lcom/autonavi/amapauto/Hook;->a(Ljava/lang/String;)V

    .line 6
    new-instance v2, Ljava/lang/StringBuilder;

    invoke-direct {v2}, Ljava/lang/StringBuilder;-><init>()V

    const-string v3, "hideCover taskId: "

    invoke-virtual {v2, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {p0}, Landroid/app/Activity;->getTaskId()I

    move-result v3

    invoke-virtual {v2, v3}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v2

    const/4 v3, 0x0

    new-array v4, v3, [Ljava/lang/Object;

    const-string v5, "BaseNativeActivity"

    invoke-static {v5, v2, v4}, Lt80;->a(Ljava/lang/String;Ljava/lang/String;[Ljava/lang/Object;)V

    .line 7
    invoke-static {v3}, Lmk0;->b(Z)V

    const/4 v2, 0x1

    .line 8
    sput-boolean v2, Lcom/autonavi/amapauto/MapApplication;->m:Z

    .line 9
    :try_start_34
    iget-object v2, p0, Lpd;->c:Landroid/view/View;

    if-eqz v2, :cond_67

    .line 10
    iget-object v0, p0, Lpd;->c:Landroid/view/View;

    iget-object v2, p0, Lpd;->k:Lpd$e;

    invoke-virtual {v0, v2}, Landroid/view/View;->removeCallbacks(Ljava/lang/Runnable;)Z

    .line 11
    invoke-static {}, Lba0;->i()Z

    move-result v0

    if-nez v0, :cond_57

    .line 12
    iget-object v0, p0, Lpd;->c:Landroid/view/View;

    invoke-virtual {v0}, Landroid/view/View;->clearAnimation()V

    .line 13
    iget-object v0, p0, Lpd;->c:Landroid/view/View;

    const/16 v2, 0x8

    invoke-virtual {v0, v2}, Landroid/view/View;->setVisibility(I)V

    .line 14
    iget-object v0, p0, Lpd;->c:Landroid/view/View;

    const/4 v2, 0x0

    invoke-virtual {v0, v2}, Landroid/view/View;->setBackgroundDrawable(Landroid/graphics/drawable/Drawable;)V

    .line 15
    :cond_57
    iget-object v0, p0, Lpd;->c:Landroid/view/View;

    invoke-virtual {v0}, Landroid/view/View;->getVisibility()I

    move-result v0

    if-nez v0, :cond_6f

    const-string v0, "mCover is VISIBLE"

    new-array v2, v3, [Ljava/lang/Object;

    .line 16
    invoke-static {v5, v0, v2}, Lt80;->a(Ljava/lang/String;Ljava/lang/String;[Ljava/lang/Object;)V

    goto :goto_6f

    :cond_67
    new-array v2, v3, [Ljava/lang/Object;

    .line 17
    invoke-static {v5, v0, v2}, Lt80;->a(Ljava/lang/String;Ljava/lang/String;[Ljava/lang/Object;)V

    .line 18
    invoke-static {v0}, Lkk0;->b(Ljava/lang/String;)V

    .line 19
    :cond_6f
    :goto_6f
    iget-object v0, p0, Lpd;->d:Lcom/autonavi/amapauto/MapSurfaceView;

    if-eqz v0, :cond_a7

    iget-object v0, p0, Lpd;->d:Lcom/autonavi/amapauto/MapSurfaceView;

    invoke-virtual {v0}, Landroid/view/SurfaceView;->getVisibility()I

    move-result v0

    const/4 v2, 0x4

    if-ne v0, v2, :cond_a7

    .line 20
    iget-object v0, p0, Lpd;->d:Lcom/autonavi/amapauto/MapSurfaceView;

    invoke-virtual {v0, v3}, Landroid/view/SurfaceView;->setVisibility(I)V

    .line 21
    invoke-static {}, Lxd;->z()Lxd;

    move-result-object v0

    iget-object v2, p0, Lpd;->d:Lcom/autonavi/amapauto/MapSurfaceView;

    invoke-virtual {v0, v2}, Lxd;->a(Landroid/view/View;)V
    :try_end_8a
    .catch Ljava/lang/Exception; {:try_start_34 .. :try_end_8a} :catch_8b

    goto :goto_a7

    :catch_8b
    move-exception v0

    .line 22
    new-instance v2, Ljava/lang/StringBuilder;

    invoke-direct {v2}, Ljava/lang/StringBuilder;-><init>()V

    const-string v4, "hideCover Exception "

    invoke-virtual {v2, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v2, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v0

    new-array v2, v3, [Ljava/lang/Object;

    invoke-static {v5, v0, v2}, Lt80;->a(Ljava/lang/String;Ljava/lang/String;[Ljava/lang/Object;)V

    const-string v0, "hideCover Exception"

    .line 23
    invoke-static {v0}, Lkk0;->b(Ljava/lang/String;)V

    .line 24
    :cond_a7
    :goto_a7
    invoke-static {}, Ljk0;->g()Ljk0;

    move-result-object v0

    new-instance v2, Lpd$c;

    invoke-direct {v2, p0}, Lpd$c;-><init>(Lpd;)V

    const-wide/16 v3, 0xc8

    invoke-virtual {v0, v2, v3, v4}, Ljk0;->a(Ljava/lang/Runnable;J)V

    .line 25
    invoke-static {v1}, Lcom/autonavi/amapauto/Debug/AutoSysTrace;->EndSection(Ljava/lang/String;)V

    return-void
.end method

.method public dispatchTouchEvent(Landroid/view/MotionEvent;)Z
    .registers 4

    invoke-static {p0, p1}, Lautohelper/multiplescreen/GestureBridge;->onTouch(Landroid/app/Activity;Landroid/view/MotionEvent;)Z

    move-result v0

    if-eqz v0, :cond_hy0

    const/4 v0, 0x1

    return v0

    :cond_hy0
    .line 1
    :try_start_0
    invoke-super {p0, p1}, Landroid/app/Activity;->dispatchTouchEvent(Landroid/view/MotionEvent;)Z

    .line 4
    move-result p1
    :try_end_4
    .catch Ljava/lang/SecurityException; {:try_start_0 .. :try_end_4} :catch_hy5

    .line 5
    return p1

    .line 6
    :catch_hy5
    const/4 p1, 0x1

    .line 7
    return p1
.end method

.method public e()V
    .registers 8

    .line 2
    sget-object v0, Lcom/autonavi/eaglet/surfacemng/cfg/Config;->wndReuse:Lcom/autonavi/eaglet/surfacemng/cfg/Config$b;

    invoke-virtual {v0}, Lcom/autonavi/eaglet/surfacemng/cfg/Config$b;->c()Z

    move-result v0

    if-eqz v0, :cond_c

    .line 3
    invoke-virtual {p0}, Lpd;->f()V

    return-void

    .line 4
    :cond_c
    invoke-virtual {p0}, Landroid/app/Activity;->getResources()Landroid/content/res/Resources;

    move-result-object v0

    const v1, 0x7f090004

    invoke-virtual {v0, v1}, Landroid/content/res/Resources;->getInteger(I)I

    move-result v0

    const/4 v1, 0x1

    new-array v2, v1, [Ljava/lang/Object;

    .line 5
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v3

    const/4 v4, 0x0

    aput-object v3, v2, v4

    const-string v3, "Activity"

    const-string v5, "customDensity:{?}"

    invoke-static {v3, v5, v2}, Lt80;->a(Ljava/lang/String;Ljava/lang/String;[Ljava/lang/Object;)V

    if-lez v0, :cond_38

    .line 6
    invoke-virtual {p0}, Landroid/app/Activity;->getResources()Landroid/content/res/Resources;

    move-result-object v2

    invoke-virtual {v2}, Landroid/content/res/Resources;->getDisplayMetrics()Landroid/util/DisplayMetrics;

    move-result-object v2

    int-to-float v0, v0

    const/high16 v5, 0x3f800000    # 1.0f

    mul-float/2addr v0, v5

    .line 7
    iput v0, v2, Landroid/util/DisplayMetrics;->density:F

    :cond_38
    const v0, 0x7f0b0064

    .line 8
    :try_start_3b
    invoke-virtual {p0, v0}, Landroid/app/Activity;->setContentView(I)V
    :try_end_3e
    .catch Ljava/lang/RuntimeException; {:try_start_3b .. :try_end_3e} :catch_e8

    const v0, 0x7f0800c5

    .line 9
    invoke-virtual {p0, v0}, Landroid/app/Activity;->findViewById(I)Landroid/view/View;

    move-result-object v0

    iput-object v0, p0, Lpd;->c:Landroid/view/View;

    const v0, 0x7f080122

    .line 10
    invoke-virtual {p0, v0}, Landroid/app/Activity;->findViewById(I)Landroid/view/View;

    move-result-object v0

    check-cast v0, Lcom/autonavi/amapauto/MapSurfaceView;

    iput-object v0, p0, Lpd;->d:Lcom/autonavi/amapauto/MapSurfaceView;

    .line 11
    iget-object v2, p0, Lpd;->c:Landroid/view/View;

    const-string v3, "BaseNativeActivity"

    if-nez v2, :cond_65

    new-array v0, v4, [Ljava/lang/Object;

    const-string v1, "mCover is Null exit"

    .line 12
    invoke-static {v3, v1, v0}, Lt80;->a(Ljava/lang/String;Ljava/lang/String;[Ljava/lang/Object;)V

    const/16 v0, 0x68

    .line 13
    invoke-static {v0}, Ljava/lang/System;->exit(I)V

    return-void

    :cond_65
    if-eqz v0, :cond_70

    .line 14
    invoke-static {}, Lxd;->z()Lxd;

    move-result-object v0

    iget-object v2, p0, Lpd;->d:Lcom/autonavi/amapauto/MapSurfaceView;

    invoke-virtual {v0, v2}, Lxd;->a(Landroid/view/View;)V

    .line 15
    :cond_70
    new-instance v0, Ljava/lang/StringBuilder;

    invoke-direct {v0}, Ljava/lang/StringBuilder;-><init>()V

    const-string v2, "mCover init TaskId :"

    invoke-virtual {v0, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {p0}, Landroid/app/Activity;->getTaskId()I

    move-result v2

    invoke-virtual {v0, v2}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v0

    new-array v2, v4, [Ljava/lang/Object;

    invoke-static {v3, v0, v2}, Lt80;->a(Ljava/lang/String;Ljava/lang/String;[Ljava/lang/Object;)V

    .line 16
    invoke-virtual {p0}, Landroid/app/Activity;->getIntent()Landroid/content/Intent;

    move-result-object v0

    invoke-virtual {v0}, Landroid/content/Intent;->getFlags()I

    move-result v0

    const/high16 v2, 0x400000

    and-int/2addr v0, v2

    if-eqz v0, :cond_9b

    .line 17
    invoke-virtual {p0}, Lpd;->d()V

    goto :goto_ab

    :cond_9b
    new-array v0, v4, [Ljava/lang/Object;

    const-string v2, "postDelayed Cover"

    .line 18
    invoke-static {v3, v2, v0}, Lt80;->a(Ljava/lang/String;Ljava/lang/String;[Ljava/lang/Object;)V

    .line 19
    iget-object v0, p0, Lpd;->c:Landroid/view/View;

    iget-object v2, p0, Lpd;->k:Lpd$e;

    const-wide/16 v5, 0x1f40

    invoke-virtual {v0, v2, v5, v6}, Landroid/view/View;->postDelayed(Ljava/lang/Runnable;J)Z

    :goto_ab
    const v0, 0x7f0801df

    .line 20
    invoke-virtual {p0, v0}, Landroid/app/Activity;->findViewById(I)Landroid/view/View;

    move-result-object v0

    check-cast v0, Landroid/view/SurfaceView;

    iput-object v0, p0, Lpd;->l:Landroid/view/SurfaceView;

    if-nez v0, :cond_c5

    new-array v0, v4, [Ljava/lang/Object;

    const-string v1, "ui surface is Null exit"

    .line 21
    invoke-static {v3, v1, v0}, Lt80;->a(Ljava/lang/String;Ljava/lang/String;[Ljava/lang/Object;)V

    const/16 v0, 0x69

    .line 22
    invoke-static {v0}, Ljava/lang/System;->exit(I)V

    return-void

    .line 23
    :cond_c5
    invoke-virtual {v0, v1}, Landroid/view/SurfaceView;->setZOrderMediaOverlay(Z)V

    .line 24
    iget-object v0, p0, Lpd;->l:Landroid/view/SurfaceView;

    invoke-virtual {v0}, Landroid/view/SurfaceView;->getHolder()Landroid/view/SurfaceHolder;

    move-result-object v0

    invoke-interface {v0, v1}, Landroid/view/SurfaceHolder;->setFormat(I)V

    .line 25
    iget-object v0, p0, Lpd;->l:Landroid/view/SurfaceView;

    invoke-virtual {v0}, Landroid/view/SurfaceView;->getHolder()Landroid/view/SurfaceHolder;

    move-result-object v0

    invoke-interface {v0, p0}, Landroid/view/SurfaceHolder;->addCallback(Landroid/view/SurfaceHolder$Callback;)V

    .line 26
    new-instance v0, Lpd$g;

    const/4 v1, 0x0

    invoke-direct {v0, p0, v1}, Lpd$g;-><init>(Lpd;Lpd$a;)V

    iput-object v0, p0, Lpd;->n:Lpd$g;

    .line 27
    iget-object v1, p0, Lpd;->l:Landroid/view/SurfaceView;

    invoke-virtual {v1, v0}, Landroid/view/SurfaceView;->setOnTouchListener(Landroid/view/View$OnTouchListener;)V

    return-void

    :catch_e8
    move-exception v0

    new-array v1, v1, [Ljava/lang/Object;

    .line 28
    invoke-virtual {v0}, Ljava/lang/RuntimeException;->toString()Ljava/lang/String;

    move-result-object v0

    aput-object v0, v1, v4

    const-string v0, "setContentView:{?}"

    invoke-static {v3, v0, v1}, Lt80;->a(Ljava/lang/String;Ljava/lang/String;[Ljava/lang/Object;)V

    const/16 v0, 0x67

    .line 29
    invoke-static {v0}, Ljava/lang/System;->exit(I)V

    return-void
.end method

.method public f()V
    .registers 3

    const v0, 0x7f0b0065

    .line 2
    invoke-virtual {p0, v0}, Landroid/app/Activity;->setContentView(I)V

    const v0, 0x7f0801df

    .line 3
    invoke-virtual {p0, v0}, Landroid/app/Activity;->findViewById(I)Landroid/view/View;

    move-result-object v0

    check-cast v0, Landroid/view/SurfaceView;

    iput-object v0, p0, Lpd;->l:Landroid/view/SurfaceView;

    const/4 v1, 0x1

    .line 4
    invoke-virtual {v0, v1}, Landroid/view/SurfaceView;->setZOrderMediaOverlay(Z)V

    .line 5
    iget-object v0, p0, Lpd;->l:Landroid/view/SurfaceView;

    invoke-virtual {v0}, Landroid/view/SurfaceView;->getHolder()Landroid/view/SurfaceHolder;

    move-result-object v0

    invoke-interface {v0, v1}, Landroid/view/SurfaceHolder;->setFormat(I)V

    .line 6
    iget-object v0, p0, Lpd;->l:Landroid/view/SurfaceView;

    invoke-virtual {v0}, Landroid/view/SurfaceView;->getHolder()Landroid/view/SurfaceHolder;

    move-result-object v0

    invoke-interface {v0, p0}, Landroid/view/SurfaceHolder;->addCallback(Landroid/view/SurfaceHolder$Callback;)V

    .line 7
    new-instance v0, Lpd$g;

    const/4 v1, 0x0

    invoke-direct {v0, p0, v1}, Lpd$g;-><init>(Lpd;Lpd$a;)V

    iput-object v0, p0, Lpd;->n:Lpd$g;

    .line 8
    iget-object v1, p0, Lpd;->l:Landroid/view/SurfaceView;

    invoke-virtual {v1, v0}, Landroid/view/SurfaceView;->setOnTouchListener(Landroid/view/View$OnTouchListener;)V

    return-void
.end method

.method public g()V
    .registers 5

    .line 2
    invoke-static {}, Lo80;->a()Lo80$a;

    move-result-object v0

    iget v0, v0, Lo80$a;->b:I

    iput v0, p0, Lpd;->g:I

    .line 3
    invoke-static {}, Lo80;->a()Lo80$a;

    move-result-object v0

    iget v0, v0, Lo80$a;->a:I

    iput v0, p0, Lpd;->h:I

    .line 4
    invoke-static {}, Lud;->b()Z

    move-result v0

    const/4 v1, 0x0

    if-eqz v0, :cond_a4

    .line 5
    invoke-virtual {p0}, Landroid/app/Activity;->getResources()Landroid/content/res/Resources;

    move-result-object v0

    invoke-virtual {v0}, Landroid/content/res/Resources;->getConfiguration()Landroid/content/res/Configuration;

    move-result-object v0

    .line 6
    iget v0, v0, Landroid/content/res/Configuration;->orientation:I

    .line 7
    iget-object v2, p0, Lpd;->l:Landroid/view/SurfaceView;

    if-nez v2, :cond_26

    return-void

    .line 8
    :cond_26
    invoke-virtual {v2}, Landroid/view/SurfaceView;->getWidth()I

    move-result v2

    iget-object v3, p0, Lpd;->l:Landroid/view/SurfaceView;

    invoke-virtual {v3}, Landroid/view/SurfaceView;->getHeight()I

    move-result v3

    if-ne v2, v3, :cond_34

    const/4 v2, 0x1

    goto :goto_35

    :cond_34
    move v2, v1

    :goto_35
    const/4 v3, 0x2

    if-ne v0, v3, :cond_75

    .line 9
    iget-object v0, p0, Lpd;->l:Landroid/view/SurfaceView;

    invoke-virtual {v0}, Landroid/view/SurfaceView;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    move-result-object v0

    check-cast v0, Landroid/widget/FrameLayout$LayoutParams;

    if-eqz v2, :cond_4b

    .line 10
    iget v3, p0, Lpd;->h:I

    iput v3, v0, Landroid/widget/FrameLayout$LayoutParams;->width:I

    .line 11
    iget v3, p0, Lpd;->g:I

    iput v3, v0, Landroid/widget/FrameLayout$LayoutParams;->height:I

    goto :goto_51

    .line 12
    :cond_4b
    iget v3, p0, Lpd;->g:I

    iput v3, v0, Landroid/widget/FrameLayout$LayoutParams;->width:I

    .line 13
    iput v3, v0, Landroid/widget/FrameLayout$LayoutParams;->height:I

    .line 14
    :goto_51
    iget-object v3, p0, Lpd;->l:Landroid/view/SurfaceView;

    invoke-virtual {v3, v0}, Landroid/view/SurfaceView;->setLayoutParams(Landroid/view/ViewGroup$LayoutParams;)V

    .line 15
    iget-object v3, p0, Lpd;->d:Lcom/autonavi/amapauto/MapSurfaceView;

    invoke-virtual {v3}, Landroid/view/SurfaceView;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    move-result-object v3

    check-cast v3, Landroid/widget/FrameLayout$LayoutParams;

    if-eqz v2, :cond_69

    .line 16
    iget v2, p0, Lpd;->h:I

    iput v2, v3, Landroid/widget/FrameLayout$LayoutParams;->width:I

    .line 17
    iget v2, p0, Lpd;->g:I

    iput v2, v0, Landroid/widget/FrameLayout$LayoutParams;->height:I

    goto :goto_6f

    .line 18
    :cond_69
    iget v0, p0, Lpd;->g:I

    iput v0, v3, Landroid/widget/FrameLayout$LayoutParams;->width:I

    .line 19
    iput v0, v3, Landroid/widget/FrameLayout$LayoutParams;->height:I

    .line 20
    :goto_6f
    iget-object v0, p0, Lpd;->d:Lcom/autonavi/amapauto/MapSurfaceView;

    invoke-virtual {v0, v3}, Landroid/view/SurfaceView;->setLayoutParams(Landroid/view/ViewGroup$LayoutParams;)V

    goto :goto_a4

    .line 21
    :cond_75
    iget-object v0, p0, Lpd;->l:Landroid/view/SurfaceView;

    invoke-virtual {v0}, Landroid/view/SurfaceView;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    move-result-object v0

    check-cast v0, Landroid/widget/FrameLayout$LayoutParams;

    .line 22
    iget v2, p0, Lpd;->h:I

    iput v2, v0, Landroid/widget/FrameLayout$LayoutParams;->width:I

    .line 23
    iget v2, p0, Lpd;->g:I

    iput v2, v0, Landroid/widget/FrameLayout$LayoutParams;->height:I

    .line 24
    iget-object v2, p0, Lpd;->l:Landroid/view/SurfaceView;

    invoke-virtual {v2, v0}, Landroid/view/SurfaceView;->setLayoutParams(Landroid/view/ViewGroup$LayoutParams;)V

    .line 25
    iget-object v0, p0, Lpd;->d:Lcom/autonavi/amapauto/MapSurfaceView;

    invoke-virtual {v0}, Landroid/view/SurfaceView;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    move-result-object v0

    check-cast v0, Landroid/widget/FrameLayout$LayoutParams;

    .line 26
    iget v2, p0, Lpd;->h:I

    iput v2, v0, Landroid/widget/FrameLayout$LayoutParams;->width:I

    .line 27
    iget v2, p0, Lpd;->g:I

    iput v2, v0, Landroid/widget/FrameLayout$LayoutParams;->height:I

    .line 28
    iget-object v2, p0, Lpd;->l:Landroid/view/SurfaceView;

    invoke-virtual {v2, v0}, Landroid/view/SurfaceView;->setLayoutParams(Landroid/view/ViewGroup$LayoutParams;)V

    .line 29
    iget-object v2, p0, Lpd;->d:Lcom/autonavi/amapauto/MapSurfaceView;

    invoke-virtual {v2, v0}, Landroid/view/SurfaceView;->setLayoutParams(Landroid/view/ViewGroup$LayoutParams;)V

    .line 30
    :cond_a4
    :goto_a4
    invoke-static {p0}, Lzp;->a(Landroid/app/Activity;)I

    move-result v0

    .line 31
    invoke-static {}, Lcom/autonavi/amapauto/framework/AutoLoader;->i()Lcom/autonavi/amapauto/framework/AutoLoader;

    move-result-object v2

    invoke-virtual {v2, v1, v0}, Lcom/autonavi/amapauto/framework/AutoLoader;->a(II)V

    return-void
.end method

.method public final h()V
    .registers 3

    .line 1
    iget-object v0, p0, Lpd;->r:Lyp;

    if-eqz v0, :cond_5

    return-void

    .line 2
    :cond_5
    new-instance v0, Lyp;

    const-string v1, "UI_Monitor"

    invoke-direct {v0, v1}, Lyp;-><init>(Ljava/lang/String;)V

    iput-object v0, p0, Lpd;->r:Lyp;

    .line 3
    invoke-virtual {v0}, Landroid/os/HandlerThread;->start()V

    .line 4
    new-instance v0, Lpd$a;

    iget-object v1, p0, Lpd;->r:Lyp;

    invoke-virtual {v1}, Landroid/os/HandlerThread;->getLooper()Landroid/os/Looper;

    move-result-object v1

    invoke-direct {v0, p0, v1}, Lpd$a;-><init>(Lpd;Landroid/os/Looper;)V

    iput-object v0, p0, Lpd;->s:Landroid/os/Handler;

    return-void
.end method

.method public i()Z
    .registers 2

    const-string v0, "power"

    .line 1
    invoke-virtual {p0, v0}, Landroid/app/Activity;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;

    move-result-object v0

    check-cast v0, Landroid/os/PowerManager;

    if-eqz v0, :cond_f

    .line 2
    invoke-virtual {v0}, Landroid/os/PowerManager;->isScreenOn()Z

    move-result v0

    return v0

    :cond_f
    const/4 v0, 0x1

    return v0
.end method

.method public final j()V
    .registers 2

    .line 1
    iget-object v0, p0, Lpd;->b:Lhq;

    if-nez v0, :cond_e

    .line 2
    new-instance v0, Lpd$b;

    invoke-direct {v0, p0}, Lpd$b;-><init>(Lpd;)V

    iput-object v0, p0, Lpd;->b:Lhq;

    .line 3
    invoke-static {v0}, Lcom/autonavi/amapauto/jni/GAdaAndroid;->addNaviStatusChangeListener(Lhq;)V

    :cond_e
    return-void
.end method

.method public onConfigurationChanged(Landroid/content/res/Configuration;)V
    .registers 2

    .line 1
    invoke-super {p0, p1}, Landroid/app/Activity;->onConfigurationChanged(Landroid/content/res/Configuration;)V

    .line 2
    invoke-virtual {p0}, Lpd;->g()V

    .line 3
    invoke-static {}, Lup;->h()Lup;

    move-result-object p1

    invoke-virtual {p1}, Lup;->a()V

    return-void
.end method

.method public onCreate(Landroid/os/Bundle;)V
    .registers 9

    const/4 v0, 0x0

    .line 1
    invoke-static {v0}, Lkk0;->c(I)V

    .line 2
    invoke-static {}, Lvp;->a()Z

    move-result v1

    const/4 v2, 0x1

    const-string v3, "AutoNativeActivity"

    if-eqz v1, :cond_2c

    .line 3
    invoke-super {p0, p1}, Landroid/app/Activity;->onCreate(Landroid/os/Bundle;)V

    new-array p1, v2, [Ljava/lang/Object;

    .line 4
    invoke-virtual {p0}, Landroid/app/Activity;->getTaskId()I

    move-result v1

    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v1

    aput-object v1, p1, v0

    const-string v0, "finishing status , taskId = {?}"

    invoke-static {v3, v0, p1}, Lt80;->a(Ljava/lang/String;Ljava/lang/String;[Ljava/lang/Object;)V

    const-string p1, "Finishing status"

    .line 5
    invoke-static {p1}, Lkk0;->b(Ljava/lang/String;)V

    const/16 p1, 0x65

    .line 6
    invoke-static {p1}, Ljava/lang/System;->exit(I)V

    return-void

    .line 7
    :cond_2c
    invoke-static {}, Lmk0;->a()I

    move-result v1

    int-to-long v4, v1

    new-array v1, v2, [Ljava/lang/Object;

    .line 8
    invoke-virtual {p0}, Landroid/app/Activity;->getTaskId()I

    move-result v6

    invoke-static {v6}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v6

    aput-object v6, v1, v0

    const-string v6, "onCreate, taskId = {?}"

    invoke-static {v3, v6, v1}, Lt80;->a(Ljava/lang/String;Ljava/lang/String;[Ljava/lang/Object;)V

    new-array v1, v2, [Ljava/lang/Object;

    .line 9
    invoke-static {v4, v5}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    move-result-object v2

    aput-object v2, v1, v0

    const-string v2, "getActivityState code = {?}"

    invoke-static {v3, v2, v1}, Lt80;->a(Ljava/lang/String;Ljava/lang/String;[Ljava/lang/Object;)V

    .line 10
    new-instance v1, Ljava/lang/StringBuilder;

    invoke-direct {v1}, Ljava/lang/StringBuilder;-><init>()V

    const-string v2, "Intent :"

    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {p0}, Landroid/app/Activity;->getIntent()Landroid/content/Intent;

    move-result-object v2

    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v1

    new-array v2, v0, [Ljava/lang/Object;

    invoke-static {v3, v1, v2}, Lt80;->a(Ljava/lang/String;Ljava/lang/String;[Ljava/lang/Object;)V

    const-wide/16 v1, 0x1

    cmp-long v1, v4, v1

    const-string v2, "Activity"

    if-eqz v1, :cond_92

    .line 11
    invoke-super {p0, p1}, Landroid/app/Activity;->onCreate(Landroid/os/Bundle;)V

    .line 12
    invoke-static {}, Lxd;->z()Lxd;

    move-result-object p1

    invoke-virtual {p0}, Landroid/app/Activity;->getIntent()Landroid/content/Intent;

    move-result-object v1

    invoke-virtual {p1, v1}, Lxd;->a(Landroid/content/Intent;)V

    const-string p1, "cache activity finish"

    .line 13
    invoke-static {v2, p1}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I

    new-array v0, v0, [Ljava/lang/Object;

    .line 14
    invoke-static {v3, p1, v0}, Lt80;->a(Ljava/lang/String;Ljava/lang/String;[Ljava/lang/Object;)V

    .line 15
    invoke-static {p1}, Lkk0;->b(Ljava/lang/String;)V

    const/16 p1, 0x66

    .line 16
    invoke-static {p1}, Ljava/lang/System;->exit(I)V

    return-void

    :cond_92
    const-string v1, "BaseNativeActivity onCreate"

    .line 17
    invoke-static {v1}, Lcom/autonavi/amapauto/Debug/AutoSysTrace;->BeginSection(Ljava/lang/String;)V

    .line 18
    new-instance v3, Lok0;

    const-string v6, "onCreate"

    invoke-direct {v3, v2, p0, v6}, Lok0;-><init>(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/String;)V

    .line 19
    new-instance v2, Ljava/lang/StringBuilder;

    invoke-direct {v2}, Ljava/lang/StringBuilder;-><init>()V

    const-string v6, "code:"

    invoke-virtual {v2, v6}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v2, v4, v5}, Ljava/lang/StringBuilder;->append(J)Ljava/lang/StringBuilder;

    const-string v4, " "

    invoke-virtual {v2, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    iget v4, p0, Lpd;->i:I

    invoke-virtual {v2, v4}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v2

    invoke-virtual {v3, v2}, Lok0;->a(Ljava/lang/String;)V

    .line 20
    iget v2, p0, Lpd;->i:I

    if-nez v2, :cond_167

    .line 21
    invoke-super {p0, p1}, Landroid/app/Activity;->onCreate(Landroid/os/Bundle;)V

    .line 22
    invoke-static {}, Lcom/autonavi/amapauto/framework/AutoLoader;->i()Lcom/autonavi/amapauto/framework/AutoLoader;

    move-result-object p1

    iget-boolean p1, p1, Lcom/autonavi/amapauto/framework/AutoLoader;->g:Z

    if-eqz p1, :cond_101

    .line 23
    invoke-static {}, Lmk0;->b()Z

    move-result p1

    if-eqz p1, :cond_e9

    .line 24
    invoke-static {}, Lcom/autonavi/amapauto/framework/AutoLoader;->i()Lcom/autonavi/amapauto/framework/AutoLoader;

    move-result-object p1

    iput-boolean v0, p1, Lcom/autonavi/amapauto/framework/AutoLoader;->g:Z

    .line 25
    invoke-static {}, Lcom/autonavi/amapauto/framework/AutoLoader;->i()Lcom/autonavi/amapauto/framework/AutoLoader;

    move-result-object p1

    invoke-static {}, Landroid/os/SystemClock;->uptimeMillis()J

    move-result-wide v4

    iput-wide v4, p1, Lcom/autonavi/amapauto/framework/AutoLoader;->d:J

    .line 26
    invoke-static {}, Lcom/autonavi/amapauto/framework/AutoLoader;->i()Lcom/autonavi/amapauto/framework/AutoLoader;

    move-result-object p1

    const/4 v2, 0x5

    iput v2, p1, Lcom/autonavi/amapauto/framework/AutoLoader;->h:I

    goto :goto_112

    .line 27
    :cond_e9
    invoke-static {}, Lcom/autonavi/amapauto/framework/AutoLoader;->i()Lcom/autonavi/amapauto/framework/AutoLoader;

    move-result-object p1

    iput-boolean v0, p1, Lcom/autonavi/amapauto/framework/AutoLoader;->g:Z

    .line 28
    invoke-static {}, Lcom/autonavi/amapauto/framework/AutoLoader;->i()Lcom/autonavi/amapauto/framework/AutoLoader;

    move-result-object p1

    invoke-static {}, Landroid/os/SystemClock;->uptimeMillis()J

    move-result-wide v4

    iput-wide v4, p1, Lcom/autonavi/amapauto/framework/AutoLoader;->d:J

    .line 29
    invoke-static {}, Lcom/autonavi/amapauto/framework/AutoLoader;->i()Lcom/autonavi/amapauto/framework/AutoLoader;

    move-result-object p1

    const/4 v2, 0x2

    iput v2, p1, Lcom/autonavi/amapauto/framework/AutoLoader;->h:I

    goto :goto_112

    .line 30
    :cond_101
    invoke-static {}, Lcom/autonavi/amapauto/framework/AutoLoader;->i()Lcom/autonavi/amapauto/framework/AutoLoader;

    move-result-object p1

    const/4 v2, 0x4

    iput v2, p1, Lcom/autonavi/amapauto/framework/AutoLoader;->h:I

    .line 31
    invoke-static {}, Lcom/autonavi/amapauto/framework/AutoLoader;->i()Lcom/autonavi/amapauto/framework/AutoLoader;

    move-result-object p1

    invoke-static {}, Landroid/os/SystemClock;->uptimeMillis()J

    move-result-wide v4

    iput-wide v4, p1, Lcom/autonavi/amapauto/framework/AutoLoader;->f:J

    .line 32
    :goto_112
    invoke-static {}, Lcom/autonavi/amapauto/framework/AutoLoader;->i()Lcom/autonavi/amapauto/framework/AutoLoader;

    move-result-object p1

    invoke-virtual {p1}, Lcom/autonavi/amapauto/framework/AutoLoader;->b()V

    .line 33
    invoke-static {}, Lxd;->z()Lxd;

    move-result-object p1

    invoke-virtual {p0}, Landroid/app/Activity;->getIntent()Landroid/content/Intent;

    move-result-object v2

    invoke-virtual {p1, v2}, Lxd;->a(Landroid/content/Intent;)V

    .line 34
    invoke-virtual {p0}, Landroid/app/Activity;->getTaskId()I

    move-result p1

    iput p1, p0, Lpd;->i:I

    .line 35
    invoke-static {v0}, Lmk0;->a(I)V

    .line 36
    invoke-static {}, Lxd;->z()Lxd;

    move-result-object p1

    invoke-virtual {p1, v0}, Lxd;->b(Z)V

    .line 37
    invoke-static {}, Lxd;->z()Lxd;

    move-result-object p1

    invoke-virtual {p1}, Lxd;->x()V

    .line 38
    invoke-static {}, Ljp;->i()Ljp;

    move-result-object p1

    const-string v2, "isNeedICupHMIConfig"

    invoke-virtual {p1, v2, v0}, Ljp;->a(Ljava/lang/String;Z)Z

    move-result p1

    .line 39
    invoke-static {}, Lup;->h()Lup;

    move-result-object v0

    invoke-virtual {v0, p1}, Lup;->a(Z)V

    .line 40
    invoke-static {}, Lcom/autonavi/amapauto/framework/AutoLoader;->i()Lcom/autonavi/amapauto/framework/AutoLoader;

    move-result-object p1

    const-wide/16 v4, 0x0

    invoke-virtual {p1, v4, v5}, Lcom/autonavi/amapauto/framework/AutoLoader;->b(J)V

    .line 41
    new-instance p1, Lpd$f;

    invoke-direct {p1, p0}, Lpd$f;-><init>(Lpd;)V

    sput-object p1, Lpd;->w:Lpd$f;

    .line 42
    invoke-static {}, Lxp;->a()Lxp;

    move-result-object p1

    invoke-virtual {p1, p0}, Lxp;->a(Lxp$c;)V

    .line 43
    invoke-virtual {p0}, Lpd;->j()V

    goto :goto_175

    .line 44
    :cond_167
    invoke-super {p0, p1}, Landroid/app/Activity;->onCreate(Landroid/os/Bundle;)V

    .line 45
    invoke-static {}, Lxd;->z()Lxd;

    move-result-object p1

    invoke-virtual {p0}, Landroid/app/Activity;->getIntent()Landroid/content/Intent;

    move-result-object v0

    invoke-virtual {p1, v0}, Lxd;->a(Landroid/content/Intent;)V

    .line 46
    :goto_175
    new-instance p1, Ljava/lang/StringBuilder;

    invoke-direct {p1}, Ljava/lang/StringBuilder;-><init>()V

    const-string v0, "taskId = "

    invoke-virtual {p1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {p0}, Landroid/app/Activity;->getTaskId()I

    move-result v0

    invoke-virtual {p1, v0}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    invoke-virtual {p1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p1

    invoke-virtual {v3, p1}, Lok0;->b(Ljava/lang/String;)V

    .line 47
    invoke-virtual {p0}, Lpd;->h()V

    .line 48
    invoke-static {v1}, Lcom/autonavi/amapauto/Debug/AutoSysTrace;->EndSection(Ljava/lang/String;)V

    return-void
.end method

.method public onDestroy()V
    .registers 7

    const/4 v0, 0x5

    .line 1
    invoke-static {v0}, Lkk0;->c(I)V

    const-string v0, "BaseNativeActivity onDestroy"

    .line 2
    invoke-static {v0}, Lcom/autonavi/amapauto/Debug/AutoSysTrace;->BeginSection(Ljava/lang/String;)V

    .line 3
    invoke-static {}, Lcom/autonavi/amapauto/framework/AutoLoader;->i()Lcom/autonavi/amapauto/framework/AutoLoader;

    move-result-object v1

    const/4 v2, 0x1

    const-string v3, "Activity onDestroy Begin"

    invoke-virtual {v1, v3, v2}, Lcom/autonavi/amapauto/framework/AutoLoader;->a(Ljava/lang/String;Z)V

    .line 4
    new-instance v1, Lok0;

    const-string v3, "Activity"

    const-string v4, "onDestroy"

    invoke-direct {v1, v3, p0, v4}, Lok0;-><init>(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/String;)V

    .line 5
    invoke-virtual {v1}, Lok0;->a()V

    .line 6
    invoke-static {}, Lxp;->a()Lxp;

    move-result-object v3

    const/4 v4, 0x0

    invoke-virtual {v3, v4}, Lxp;->a(Lxp$c;)V

    .line 7
    sput-object v4, Lpd;->w:Lpd$f;

    const/4 v3, 0x0

    .line 8
    invoke-static {v3}, Lmk0;->b(Z)V

    .line 9
    invoke-static {}, Lcom/autonavi/amapauto/framework/AutoLoader;->i()Lcom/autonavi/amapauto/framework/AutoLoader;

    move-result-object v3

    const-wide/16 v4, 0xf

    invoke-virtual {v3, v4, v5}, Lcom/autonavi/amapauto/framework/AutoLoader;->b(J)V

    .line 10
    invoke-virtual {p0}, Lpd;->a()V

    .line 11
    sget v3, Lif;->k:I

    sget v4, Lif;->f:I

    invoke-static {v3, v4}, Lif;->b(II)Z

    .line 12
    iget-object v3, p0, Lpd;->r:Lyp;

    if-eqz v3, :cond_47

    .line 13
    invoke-virtual {v3}, Landroid/os/HandlerThread;->quit()Z

    .line 14
    :cond_47
    :try_start_47
    invoke-super {p0}, Landroid/app/Activity;->onDestroy()V
    :try_end_4a
    .catch Ljava/lang/Exception; {:try_start_47 .. :try_end_4a} :catch_4a

    .line 15
    :catch_4a
    invoke-virtual {v1}, Lok0;->b()V

    .line 16
    invoke-static {}, Lcom/autonavi/amapauto/framework/AutoLoader;->i()Lcom/autonavi/amapauto/framework/AutoLoader;

    move-result-object v1

    const-string v3, "Activity onDestroy End"

    invoke-virtual {v1, v3, v2}, Lcom/autonavi/amapauto/framework/AutoLoader;->a(Ljava/lang/String;Z)V

    .line 17
    invoke-static {v0}, Lcom/autonavi/amapauto/Debug/AutoSysTrace;->EndSection(Ljava/lang/String;)V

    return-void
.end method

.method public onKeyDown(ILandroid/view/KeyEvent;)Z
    .registers 8

    .line 1
    invoke-static {}, Lco;->c()Lco;

    move-result-object v0

    invoke-virtual {v0, p1, p2}, Lco;->onKeyDown(ILandroid/view/KeyEvent;)Z

    move-result v0

    const/4 v1, 0x0

    const/4 v2, 0x1

    if-eqz v0, :cond_1c

    new-array p2, v2, [Ljava/lang/Object;

    .line 2
    invoke-static {p1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object p1

    aput-object p1, p2, v1

    const-string p1, "Activity"

    const-string v0, "ChannelManager onKeyDown, keyCode={?}"

    invoke-static {p1, v0, p2}, Lt80;->a(Ljava/lang/String;Ljava/lang/String;[Ljava/lang/Object;)V

    return v2

    :cond_1c
    const/4 v0, 0x4

    const-string v3, "BaseNativeActivity"

    if-ne p1, v0, :cond_45

    .line 3
    invoke-static {}, Lxd;->z()Lxd;

    move-result-object p1

    invoke-virtual {p1}, Lxd;->q()Z

    move-result p1

    .line 4
    new-instance p2, Ljava/lang/StringBuilder;

    invoke-direct {p2}, Ljava/lang/StringBuilder;-><init>()V

    const-string v4, "onKeyDown isCanUseBackBtn="

    invoke-virtual {p2, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {p2, p1}, Ljava/lang/StringBuilder;->append(Z)Ljava/lang/StringBuilder;

    invoke-virtual {p2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p2

    new-array v1, v1, [Ljava/lang/Object;

    invoke-static {v3, p2, v1}, Lt80;->a(Ljava/lang/String;Ljava/lang/String;[Ljava/lang/Object;)V

    if-eqz p1, :cond_44

    .line 5
    invoke-static {v0}, Lcom/autonavi/amapauto/jni/GAdaAndroid;->nativeOnKeyDown(I)V

    :cond_44
    return v2

    :cond_45
    const/16 v0, 0x19

    if-ne p1, v0, :cond_5a

    new-array v0, v1, [Ljava/lang/Object;

    const-string v1, "onKeyDown KEYCODE_VOLUME_DOWN"

    .line 6
    invoke-static {v3, v1, v0}, Lt80;->a(Ljava/lang/String;Ljava/lang/String;[Ljava/lang/Object;)V

    .line 7
    invoke-virtual {p0}, Lpd;->b()Z

    move-result v0

    if-eqz v0, :cond_6f

    .line 8
    invoke-static {v2}, Lcom/autonavi/amapauto/jni/AndroidAudioControl;->nativeChangeVolume(I)V

    return v2

    :cond_5a
    const/16 v0, 0x18

    if-ne p1, v0, :cond_6f

    new-array v0, v1, [Ljava/lang/Object;

    const-string v4, "onKeyDown KEYCODE_VOLUME_UP"

    .line 9
    invoke-static {v3, v4, v0}, Lt80;->a(Ljava/lang/String;Ljava/lang/String;[Ljava/lang/Object;)V

    .line 10
    invoke-virtual {p0}, Lpd;->b()Z

    move-result v0

    if-eqz v0, :cond_6f

    .line 11
    invoke-static {v1}, Lcom/autonavi/amapauto/jni/AndroidAudioControl;->nativeChangeVolume(I)V

    return v2

    .line 12
    :cond_6f
    invoke-super {p0, p1, p2}, Landroid/app/Activity;->onKeyDown(ILandroid/view/KeyEvent;)Z

    move-result p1

    return p1
.end method

.method public onKeyUp(ILandroid/view/KeyEvent;)Z
    .registers 7

    const/4 v0, 0x1

    const/4 v1, 0x0

    const-string v2, "BaseNativeActivity"

    const/16 v3, 0x19

    if-ne p1, v3, :cond_16

    new-array v1, v1, [Ljava/lang/Object;

    const-string v3, "onKeyUp KEYCODE_VOLUME_DOWN"

    .line 1
    invoke-static {v2, v3, v1}, Lt80;->a(Ljava/lang/String;Ljava/lang/String;[Ljava/lang/Object;)V

    .line 2
    invoke-virtual {p0}, Lpd;->b()Z

    move-result v1

    if-eqz v1, :cond_28

    return v0

    :cond_16
    const/16 v3, 0x18

    if-ne p1, v3, :cond_28

    new-array v1, v1, [Ljava/lang/Object;

    const-string v3, "onKeyUp KEYCODE_VOLUME_UP"

    .line 3
    invoke-static {v2, v3, v1}, Lt80;->a(Ljava/lang/String;Ljava/lang/String;[Ljava/lang/Object;)V

    .line 4
    invoke-virtual {p0}, Lpd;->b()Z

    move-result v1

    if-eqz v1, :cond_28

    return v0

    .line 5
    :cond_28
    invoke-super {p0, p1, p2}, Landroid/app/Activity;->onKeyUp(ILandroid/view/KeyEvent;)Z

    move-result p1

    return p1
.end method

.method public onLowMemory()V
    .registers 4

    const/16 v0, 0x14

    .line 1
    invoke-static {v0}, Lkk0;->c(I)V

    .line 2
    invoke-static {}, Lcom/autonavi/amapauto/framework/AutoLoader;->i()Lcom/autonavi/amapauto/framework/AutoLoader;

    move-result-object v0

    const-string v1, "Activity onLowMemory"

    const/4 v2, 0x1

    invoke-virtual {v0, v1, v2}, Lcom/autonavi/amapauto/framework/AutoLoader;->a(Ljava/lang/String;Z)V

    .line 3
    invoke-super {p0}, Landroid/app/Activity;->onLowMemory()V

    const-string v0, "Activity"

    const-string v1, "onLowMemory"

    .line 4
    invoke-static {v0, v1}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I

    .line 5
    invoke-static {}, Lup;->h()Lup;

    move-result-object v0

    invoke-virtual {v0}, Lup;->f()V

    return-void
.end method

.method public onMultiWindowModeChanged(Z)V
    .registers 4

    .line 1
    invoke-super {p0, p1}, Landroid/app/Activity;->onMultiWindowModeChanged(Z)V

    const/4 v0, 0x1

    new-array v0, v0, [Ljava/lang/Object;

    .line 2
    invoke-static {p1}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    move-result-object p1

    const/4 v1, 0x0

    aput-object p1, v0, v1

    const-string p1, "Activity"

    const-string v1, "onMultiWindowModeChanged isInMultiWindowMode={?}"

    invoke-static {p1, v1, v0}, Lt80;->a(Ljava/lang/String;Ljava/lang/String;[Ljava/lang/Object;)V

    .line 3
    invoke-static {p0}, Lcom/autonavi/amapauto/jni/GAdaAndroid;->updateFullScreenBySave(Landroid/app/Activity;)V

    return-void
.end method

.method public onMultiWindowModeChanged(ZLandroid/content/res/Configuration;)V
    .registers 5

    .line 4
    invoke-super {p0, p1, p2}, Landroid/app/Activity;->onMultiWindowModeChanged(ZLandroid/content/res/Configuration;)V

    const/4 v0, 0x2

    new-array v0, v0, [Ljava/lang/Object;

    .line 5
    invoke-static {p1}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    move-result-object p1

    const/4 v1, 0x0

    aput-object p1, v0, v1

    const/4 p1, 0x1

    aput-object p2, v0, p1

    const-string p1, "Activity"

    const-string p2, "onMultiWindowModeChanged isInMultiWindowMode={?}, newConfig={?}"

    .line 6
    invoke-static {p1, p2, v0}, Lt80;->a(Ljava/lang/String;Ljava/lang/String;[Ljava/lang/Object;)V

    .line 7
    invoke-static {p0}, Lcom/autonavi/amapauto/jni/GAdaAndroid;->updateFullScreenBySave(Landroid/app/Activity;)V

    return-void
.end method

.method public onNewIntent(Landroid/content/Intent;)V
    .registers 5

    .line 1
    new-instance v0, Lok0;

    const-string v1, "Activity"

    const-string v2, "onNewIntent"

    invoke-direct {v0, v1, p0, v2}, Lok0;-><init>(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/String;)V

    .line 2
    invoke-virtual {p1}, Landroid/content/Intent;->toString()Ljava/lang/String;

    move-result-object v1

    invoke-virtual {v0, v1}, Lok0;->a(Ljava/lang/String;)V

    .line 3
    invoke-static {}, Lxd;->z()Lxd;

    move-result-object v1

    invoke-virtual {v1, p1}, Lxd;->a(Landroid/content/Intent;)V

    .line 4
    invoke-super {p0, p1}, Landroid/app/Activity;->onNewIntent(Landroid/content/Intent;)V

    .line 5
    invoke-virtual {p0, p1}, Landroid/app/Activity;->setIntent(Landroid/content/Intent;)V

    .line 6
    invoke-virtual {v0}, Lok0;->b()V

    return-void
.end method

.method public onPause()V
    .registers 8

    const/4 v0, 0x0

    .line 1
    iput-boolean v0, p0, Lpd;->t:Z

    .line 2
    sget-object v1, Lpd;->w:Lpd$f;

    const/4 v2, 0x1

    if-eqz v1, :cond_b

    .line 3
    invoke-virtual {v1, v2}, Landroid/os/Handler;->removeMessages(I)V

    :cond_b
    const/4 v1, 0x4

    .line 4
    invoke-static {v1}, Lkk0;->c(I)V

    const-string v1, "BaseNativeActivity onPause"

    .line 5
    invoke-static {v1}, Lcom/autonavi/amapauto/Debug/AutoSysTrace;->BeginSection(Ljava/lang/String;)V

    .line 6
    invoke-static {}, Lcom/autonavi/amapauto/framework/AutoLoader;->i()Lcom/autonavi/amapauto/framework/AutoLoader;

    move-result-object v3

    const-string v4, "Activity onPause Begin"

    invoke-virtual {v3, v4, v2}, Lcom/autonavi/amapauto/framework/AutoLoader;->a(Ljava/lang/String;Z)V

    .line 7
    :try_start_1d
    invoke-super {p0}, Landroid/app/Activity;->onPause()V
    :try_end_20
    .catch Ljava/lang/Exception; {:try_start_1d .. :try_end_20} :catch_20

    .line 8
    :catch_20
    iput-boolean v0, p0, Lpd;->p:Z

    .line 9
    new-instance v3, Lok0;

    const-string v4, "Activity"

    const-string v5, "onPause"

    invoke-direct {v3, v4, p0, v5}, Lok0;-><init>(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/String;)V

    .line 10
    new-instance v4, Ljava/lang/StringBuilder;

    invoke-direct {v4}, Ljava/lang/StringBuilder;-><init>()V

    const-string v5, "isFinishing: "

    invoke-virtual {v4, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {p0}, Landroid/app/Activity;->isFinishing()Z

    move-result v5

    invoke-virtual {v4, v5}, Ljava/lang/StringBuilder;->append(Z)Ljava/lang/StringBuilder;

    invoke-virtual {v4}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v4

    invoke-virtual {v3, v4}, Lok0;->a(Ljava/lang/String;)V

    .line 11
    invoke-static {}, Lcom/autonavi/amapauto/framework/AutoLoader;->i()Lcom/autonavi/amapauto/framework/AutoLoader;

    move-result-object v4

    const-wide/16 v5, 0xd

    invoke-virtual {v4, v5, v6}, Lcom/autonavi/amapauto/framework/AutoLoader;->b(J)V

    .line 12
    invoke-virtual {p0}, Landroid/app/Activity;->isFinishing()Z

    move-result v4

    if-eqz v4, :cond_55

    .line 13
    invoke-static {v2}, Lvp;->a(Z)V

    :cond_55
    new-array v0, v0, [Ljava/lang/Object;

    const-string v4, "Float"

    const-string v5, "BaseNativeActivity onPause begin"

    .line 14
    invoke-static {v4, v5, v0}, Lt80;->a(Ljava/lang/String;Ljava/lang/String;[Ljava/lang/Object;)V

    .line 15
    invoke-static {}, Lu70;->i()Lv70;

    move-result-object v0

    invoke-virtual {v0}, Lv70;->c()V

    .line 16
    sget-object v0, Lcom/autonavi/eaglet/surfacemng/cfg/ConfigEaglet;->enablePauseRender:Lcom/autonavi/eaglet/surfacemng/cfg/ConfigEaglet$b;

    invoke-virtual {p0}, Lpd;->i()Z

    move-result v4

    xor-int/2addr v4, v2

    invoke-virtual {v0, v4}, Lcom/autonavi/eaglet/surfacemng/cfg/ConfigEaglet$b;->b(I)V

    .line 17
    invoke-static {}, Lup;->h()Lup;

    move-result-object v0

    invoke-virtual {p0}, Landroid/app/Activity;->isFinishing()Z

    move-result v4

    invoke-virtual {v0, v4}, Lup;->b(Z)V

    .line 18
    invoke-virtual {v3}, Lok0;->b()V

    .line 19
    invoke-static {}, Lcom/autonavi/amapauto/framework/AutoLoader;->i()Lcom/autonavi/amapauto/framework/AutoLoader;

    move-result-object v0

    const-string v3, "Activity onPause End"

    invoke-virtual {v0, v3, v2}, Lcom/autonavi/amapauto/framework/AutoLoader;->a(Ljava/lang/String;Z)V

    .line 20
    invoke-static {v1}, Lcom/autonavi/amapauto/Debug/AutoSysTrace;->EndSection(Ljava/lang/String;)V

    return-void
.end method

.method public onResume()V
    .registers 8

    .line 1
    sget-object v0, Lpd;->w:Lpd$f;

    const/4 v1, 0x1

    if-eqz v0, :cond_8

    .line 2
    invoke-virtual {v0, v1}, Landroid/os/Handler;->removeMessages(I)V

    :cond_8
    const/4 v0, 0x0

    .line 3
    iput-boolean v0, p0, Lpd;->o:Z

    const-string v0, "BaseNativeActivity onResume start"

    .line 4
    invoke-static {v0}, Lcom/autonavi/amapauto/Hook;->a(Ljava/lang/String;)V

    const/4 v0, 0x2

    .line 5
    invoke-static {v0}, Lkk0;->c(I)V

    .line 6
    invoke-static {}, Lzf;->x()Lzf;

    move-result-object v0

    invoke-virtual {v0}, Lzf;->a()V

    const-string v0, "BaseNativeActivity onResume"

    .line 7
    invoke-static {v0}, Lcom/autonavi/amapauto/Debug/AutoSysTrace;->BeginSection(Ljava/lang/String;)V

    .line 8
    invoke-static {}, Lcom/autonavi/amapauto/framework/AutoLoader;->i()Lcom/autonavi/amapauto/framework/AutoLoader;

    move-result-object v2

    const-string v3, "Activity onResume Init"

    invoke-virtual {v2, v3, v1}, Lcom/autonavi/amapauto/framework/AutoLoader;->a(Ljava/lang/String;Z)V

    .line 9
    new-instance v2, Lok0;

    const-string v3, "Activity"

    const-string v4, "onResume"

    invoke-direct {v2, v3, p0, v4}, Lok0;-><init>(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/String;)V

    .line 10
    invoke-virtual {v2}, Lok0;->a()V

    .line 11
    invoke-static {}, Lcom/autonavi/amapauto/framework/AutoLoader;->i()Lcom/autonavi/amapauto/framework/AutoLoader;

    move-result-object v3

    iget v3, v3, Lcom/autonavi/amapauto/framework/AutoLoader;->h:I

    const/4 v4, 0x3

    if-eqz v3, :cond_46

    invoke-static {}, Lcom/autonavi/amapauto/framework/AutoLoader;->i()Lcom/autonavi/amapauto/framework/AutoLoader;

    move-result-object v3

    iget v3, v3, Lcom/autonavi/amapauto/framework/AutoLoader;->h:I

    if-ne v3, v4, :cond_5d

    .line 12
    :cond_46
    invoke-static {}, Lcom/autonavi/amapauto/framework/AutoLoader;->i()Lcom/autonavi/amapauto/framework/AutoLoader;

    move-result-object v3

    invoke-static {}, Landroid/os/SystemClock;->uptimeMillis()J

    move-result-wide v5

    iput-wide v5, v3, Lcom/autonavi/amapauto/framework/AutoLoader;->e:J

    .line 13
    invoke-static {}, Lcom/autonavi/amapauto/framework/AutoLoader;->i()Lcom/autonavi/amapauto/framework/AutoLoader;

    move-result-object v3

    iput v4, v3, Lcom/autonavi/amapauto/framework/AutoLoader;->h:I

    .line 14
    invoke-static {}, Lcom/autonavi/amapauto/framework/AutoLoader;->i()Lcom/autonavi/amapauto/framework/AutoLoader;

    move-result-object v3

    invoke-virtual {v3}, Lcom/autonavi/amapauto/framework/AutoLoader;->b()V

    .line 15
    :cond_5d
    invoke-static {}, Lcom/autonavi/amapauto/framework/AutoLoader;->i()Lcom/autonavi/amapauto/framework/AutoLoader;

    move-result-object v3

    const-wide/16 v4, 0xb

    invoke-virtual {v3, v4, v5}, Lcom/autonavi/amapauto/framework/AutoLoader;->b(J)V

    .line 16
    :try_start_66
    invoke-super {p0}, Landroid/app/Activity;->onResume()V
    :try_end_69
    .catch Ljava/lang/Exception; {:try_start_66 .. :try_end_69} :catch_69

    .line 17
    :catch_69
    iput-boolean v1, p0, Lpd;->p:Z

    .line 18
    invoke-static {}, Lup;->h()Lup;

    move-result-object v3

    invoke-virtual {v3}, Lup;->d()V

    .line 19
    invoke-virtual {v2}, Lok0;->b()V

    .line 20
    invoke-static {}, Lcom/autonavi/amapauto/framework/AutoLoader;->i()Lcom/autonavi/amapauto/framework/AutoLoader;

    move-result-object v2

    const-string v3, "Activity onResume End"

    invoke-virtual {v2, v3, v1}, Lcom/autonavi/amapauto/framework/AutoLoader;->a(Ljava/lang/String;Z)V

    .line 21
    invoke-static {v0}, Lcom/autonavi/amapauto/Debug/AutoSysTrace;->EndSection(Ljava/lang/String;)V

    const-string v0, "BaseNativeActivity onResume end"

    .line 22
    invoke-static {v0}, Lcom/autonavi/amapauto/Hook;->a(Ljava/lang/String;)V

    return-void
.end method

.method public onSaveInstanceState(Landroid/os/Bundle;)V
    .registers 2

    .line 1
    invoke-super {p0, p1}, Landroid/app/Activity;->onSaveInstanceState(Landroid/os/Bundle;)V

    return-void
.end method

.method public onStart()V
    .registers 9

    const-string v0, "BaseNativeActivity onStart begin"

    .line 1
    invoke-static {v0}, Lcom/autonavi/amapauto/Hook;->a(Ljava/lang/String;)V

    const/4 v1, 0x1

    .line 2
    invoke-static {v1}, Lkk0;->c(I)V

    const-string v2, "BaseNativeActivity onStart"

    .line 3
    invoke-static {v2}, Lcom/autonavi/amapauto/Debug/AutoSysTrace;->BeginSection(Ljava/lang/String;)V

    .line 4
    invoke-static {}, Lcom/autonavi/amapauto/framework/AutoLoader;->i()Lcom/autonavi/amapauto/framework/AutoLoader;

    move-result-object v3

    const-string v4, "Activity onStart Init"

    invoke-virtual {v3, v4, v1}, Lcom/autonavi/amapauto/framework/AutoLoader;->a(Ljava/lang/String;Z)V

    .line 5
    invoke-static {}, Lcom/autonavi/amapauto/framework/AutoLoader;->i()Lcom/autonavi/amapauto/framework/AutoLoader;

    move-result-object v3

    iget v3, v3, Lcom/autonavi/amapauto/framework/AutoLoader;->h:I

    const/4 v4, 0x3

    if-eqz v3, :cond_28

    invoke-static {}, Lcom/autonavi/amapauto/framework/AutoLoader;->i()Lcom/autonavi/amapauto/framework/AutoLoader;

    move-result-object v3

    iget v3, v3, Lcom/autonavi/amapauto/framework/AutoLoader;->h:I

    if-ne v3, v4, :cond_3f

    .line 6
    :cond_28
    invoke-static {}, Lcom/autonavi/amapauto/framework/AutoLoader;->i()Lcom/autonavi/amapauto/framework/AutoLoader;

    move-result-object v3

    invoke-static {}, Landroid/os/SystemClock;->uptimeMillis()J

    move-result-wide v5

    iput-wide v5, v3, Lcom/autonavi/amapauto/framework/AutoLoader;->e:J

    .line 7
    invoke-static {}, Lcom/autonavi/amapauto/framework/AutoLoader;->i()Lcom/autonavi/amapauto/framework/AutoLoader;

    move-result-object v3

    iput v4, v3, Lcom/autonavi/amapauto/framework/AutoLoader;->h:I

    .line 8
    invoke-static {}, Lcom/autonavi/amapauto/framework/AutoLoader;->i()Lcom/autonavi/amapauto/framework/AutoLoader;

    move-result-object v3

    invoke-virtual {v3}, Lcom/autonavi/amapauto/framework/AutoLoader;->b()V

    :cond_3f
    const/4 v3, 0x0

    .line 9
    iput-boolean v3, p0, Lpd;->o:Z

    .line 10
    :try_start_42
    invoke-super {p0}, Landroid/app/Activity;->onStart()V
    :try_end_45
    .catch Ljava/lang/Exception; {:try_start_42 .. :try_end_45} :catch_45

    .line 11
    :catch_45
    iget-object v4, p0, Lpd;->l:Landroid/view/SurfaceView;

    if-eqz v4, :cond_4e

    .line 12
    iget-object v5, p0, Lpd;->n:Lpd$g;

    invoke-virtual {v4, v5}, Landroid/view/SurfaceView;->setOnTouchListener(Landroid/view/View$OnTouchListener;)V

    .line 13
    :cond_4e
    iget-object v4, p0, Lpd;->d:Lcom/autonavi/amapauto/MapSurfaceView;

    if-eqz v4, :cond_5b

    .line 14
    invoke-static {}, Lxd;->z()Lxd;

    move-result-object v4

    iget-object v5, p0, Lpd;->d:Lcom/autonavi/amapauto/MapSurfaceView;

    invoke-virtual {v4, v5}, Lxd;->a(Landroid/view/View;)V

    .line 15
    :cond_5b
    new-instance v4, Lok0;

    const-string v5, "Activity"

    const-string v6, "onStart"

    invoke-direct {v4, v5, p0, v6}, Lok0;-><init>(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/String;)V

    .line 16
    invoke-virtual {v4}, Lok0;->a()V

    .line 17
    invoke-static {}, Lcom/autonavi/amapauto/framework/AutoLoader;->i()Lcom/autonavi/amapauto/framework/AutoLoader;

    move-result-object v5

    const-wide/16 v6, 0xa

    invoke-virtual {v5, v6, v7}, Lcom/autonavi/amapauto/framework/AutoLoader;->b(J)V

    .line 18
    invoke-static {}, Lup;->h()Lup;

    move-result-object v5

    invoke-virtual {v5}, Lup;->e()V

    new-array v3, v3, [Ljava/lang/Object;

    const-string v5, "Float"

    .line 19
    invoke-static {v5, v0, v3}, Lt80;->a(Ljava/lang/String;Ljava/lang/String;[Ljava/lang/Object;)V

    .line 20
    invoke-static {}, Lcom/autonavi/autofloat/FloatWindowManagerNative;->existFloatWindowShown()Z

    move-result v0

    if-eqz v0, :cond_87

    .line 21
    invoke-static {}, Lcom/autonavi/autofloat/FloatWindowManagerNative;->hideFloatWindow()V

    .line 22
    :cond_87
    invoke-virtual {v4}, Lok0;->b()V

    .line 23
    invoke-static {}, Lcom/autonavi/amapauto/framework/AutoLoader;->i()Lcom/autonavi/amapauto/framework/AutoLoader;

    move-result-object v0

    const-string v3, "Activity onStart End"

    invoke-virtual {v0, v3, v1}, Lcom/autonavi/amapauto/framework/AutoLoader;->a(Ljava/lang/String;Z)V

    .line 24
    invoke-static {v2}, Lcom/autonavi/amapauto/Debug/AutoSysTrace;->EndSection(Ljava/lang/String;)V

    const-string v0, "BaseNativeActivity onStart end"

    .line 25
    invoke-static {v0}, Lcom/autonavi/amapauto/Hook;->a(Ljava/lang/String;)V

    .line 26
    sget-object v0, Lpd;->w:Lpd$f;

    if-eqz v0, :cond_a9

    .line 27
    invoke-virtual {v0, v1}, Landroid/os/Handler;->removeMessages(I)V

    .line 28
    sget-object v0, Lpd;->w:Lpd$f;

    const-wide/16 v2, 0x7d0

    invoke-virtual {v0, v1, v2, v3}, Landroid/os/Handler;->sendEmptyMessageDelayed(IJ)Z

    :cond_a9
    return-void
.end method

.method public onStop()V
    .registers 8

    .line 1
    sget-object v0, Lpd;->w:Lpd$f;

    const/4 v1, 0x1

    if-eqz v0, :cond_8

    .line 2
    invoke-virtual {v0, v1}, Landroid/os/Handler;->removeMessages(I)V

    :cond_8
    const/4 v0, 0x3

    .line 3
    invoke-static {v0}, Lkk0;->c(I)V

    const-string v0, "BaseNativeActivity onStop"

    .line 4
    invoke-static {v0}, Lcom/autonavi/amapauto/Debug/AutoSysTrace;->BeginSection(Ljava/lang/String;)V

    .line 5
    invoke-static {}, Lcom/autonavi/amapauto/framework/AutoLoader;->i()Lcom/autonavi/amapauto/framework/AutoLoader;

    move-result-object v0

    const-string v2, "Activity onStart onStop"

    invoke-virtual {v0, v2, v1}, Lcom/autonavi/amapauto/framework/AutoLoader;->a(Ljava/lang/String;Z)V

    .line 6
    invoke-static {}, Lcom/autonavi/amapauto/framework/AutoLoader;->i()Lcom/autonavi/amapauto/framework/AutoLoader;

    move-result-object v0

    const/4 v2, 0x0

    iput v2, v0, Lcom/autonavi/amapauto/framework/AutoLoader;->h:I

    .line 7
    new-instance v0, Lok0;

    const-string v3, "Activity"

    const-string v4, "onStop"

    invoke-direct {v0, v3, p0, v4}, Lok0;-><init>(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/String;)V

    .line 8
    invoke-virtual {v0}, Lok0;->a()V

    .line 9
    iget-object v3, p0, Lpd;->c:Landroid/view/View;

    if-eqz v3, :cond_41

    .line 10
    iget-object v4, p0, Lpd;->k:Lpd$e;

    invoke-virtual {v3, v4}, Landroid/view/View;->removeCallbacks(Ljava/lang/Runnable;)Z

    .line 11
    iget-object v3, p0, Lpd;->c:Landroid/view/View;

    invoke-virtual {v3}, Landroid/view/View;->getViewTreeObserver()Landroid/view/ViewTreeObserver;

    move-result-object v3

    iget-object v4, p0, Lpd;->m:Lpd$d;

    invoke-virtual {v3, v4}, Landroid/view/ViewTreeObserver;->removeOnPreDrawListener(Landroid/view/ViewTreeObserver$OnPreDrawListener;)V

    .line 12
    :cond_41
    sget-object v3, Lpd;->w:Lpd$f;

    const/4 v4, 0x0

    invoke-virtual {v3, v4}, Landroid/os/Handler;->removeCallbacksAndMessages(Ljava/lang/Object;)V

    .line 13
    invoke-static {}, Lcom/autonavi/amapauto/framework/AutoLoader;->i()Lcom/autonavi/amapauto/framework/AutoLoader;

    move-result-object v3

    const-wide/16 v5, 0xe

    invoke-virtual {v3, v5, v6}, Lcom/autonavi/amapauto/framework/AutoLoader;->b(J)V

    .line 14
    :try_start_50
    invoke-super {p0}, Landroid/app/Activity;->onStop()V

    const-string v3, "Float"

    const-string v5, "BaseNativeActivity onStop begin"

    new-array v6, v2, [Ljava/lang/Object;

    .line 15
    invoke-static {v3, v5, v6}, Lt80;->a(Ljava/lang/String;Ljava/lang/String;[Ljava/lang/Object;)V

    .line 16
    invoke-static {}, Lup;->h()Lup;

    move-result-object v3

    invoke-virtual {p0}, Landroid/app/Activity;->isFinishing()Z

    move-result v5

    invoke-virtual {v3, v5}, Lup;->c(Z)V
    :try_end_67
    .catchall {:try_start_50 .. :try_end_67} :catchall_67

    .line 17
    :catchall_67
    iget-object v3, p0, Lpd;->l:Landroid/view/SurfaceView;

    if-eqz v3, :cond_6e

    .line 18
    invoke-virtual {v3, v4}, Landroid/view/SurfaceView;->setOnTouchListener(Landroid/view/View$OnTouchListener;)V

    .line 19
    :cond_6e
    iget-object v3, p0, Lpd;->d:Lcom/autonavi/amapauto/MapSurfaceView;

    if-eqz v3, :cond_7b

    .line 20
    invoke-static {}, Lxd;->z()Lxd;

    move-result-object v3

    iget-object v4, p0, Lpd;->d:Lcom/autonavi/amapauto/MapSurfaceView;

    invoke-virtual {v3, v4}, Lxd;->b(Landroid/view/View;)V

    .line 21
    :cond_7b
    invoke-static {}, Lwp;->c()Lwp;

    move-result-object v3

    invoke-virtual {v3, v2}, Lwp;->a(Z)V

    .line 22
    invoke-virtual {p0}, Landroid/app/Activity;->isFinishing()Z

    move-result v3

    if-eqz v3, :cond_8b

    .line 23
    invoke-static {v2}, Lvp;->a(Z)V

    .line 24
    :cond_8b
    invoke-virtual {v0}, Lok0;->b()V

    .line 25
    iput-boolean v1, p0, Lpd;->o:Z

    .line 26
    invoke-static {}, Lcom/autonavi/amapauto/framework/AutoLoader;->i()Lcom/autonavi/amapauto/framework/AutoLoader;

    move-result-object v0

    const-string v2, "Activity onStop End"

    invoke-virtual {v0, v2, v1}, Lcom/autonavi/amapauto/framework/AutoLoader;->a(Ljava/lang/String;Z)V

    const-string v0, "Activity onStop"

    .line 27
    invoke-static {v0}, Lcom/autonavi/amapauto/Debug/AutoSysTrace;->EndSection(Ljava/lang/String;)V

    return-void
.end method

.method public onWindowFocusChanged(Z)V
    .registers 6

    const/16 v0, 0x15

    .line 1
    invoke-static {v0}, Lkk0;->c(I)V

    const-string v0, "BaseNativeActivity onWindowFocusChanged"

    .line 2
    invoke-static {v0}, Lcom/autonavi/amapauto/Debug/AutoSysTrace;->BeginSection(Ljava/lang/String;)V

    .line 3
    invoke-super {p0, p1}, Landroid/app/Activity;->onWindowFocusChanged(Z)V

    const-string v1, "Activity"

    const-string v2, "onWindowFocusChanged"

    .line 4
    invoke-static {v1, v2}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I

    .line 5
    invoke-static {}, Lcom/autonavi/amapauto/framework/AutoLoader;->i()Lcom/autonavi/amapauto/framework/AutoLoader;

    move-result-object v1

    new-instance v2, Ljava/lang/StringBuilder;

    invoke-direct {v2}, Ljava/lang/StringBuilder;-><init>()V

    const-string v3, "Activity hasFocus "

    invoke-virtual {v2, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    invoke-virtual {v2, p1}, Ljava/lang/StringBuilder;->append(Z)Ljava/lang/StringBuilder;

    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v2

    const/4 v3, 0x1

    invoke-virtual {v1, v2, v3}, Lcom/autonavi/amapauto/framework/AutoLoader;->a(Ljava/lang/String;Z)V

    .line 6
    invoke-static {}, Lup;->h()Lup;

    move-result-object v1

    invoke-virtual {v1, p1}, Lup;->e(Z)V

    .line 7
    invoke-static {}, Lco;->c()Lco;

    move-result-object v1

    invoke-virtual {v1, p0, p1}, Lco;->onWindowFocusChanged(Landroid/app/Activity;Z)V

    .line 8
    invoke-static {v0}, Lcom/autonavi/amapauto/Debug/AutoSysTrace;->EndSection(Ljava/lang/String;)V

    if-eqz p1, :cond_47

    .line 9
    invoke-static {}, Lep;->h()Lep;

    move-result-object p1

    invoke-virtual {p1, p0}, Lep;->a(Landroid/app/Activity;)V

    :cond_47
    return-void
.end method

.method public surfaceChanged(Landroid/view/SurfaceHolder;III)V
    .registers 10

    const/4 v0, 0x1

    .line 1
    iput-boolean v0, p0, Lpd;->q:Z

    const/4 v1, 0x7

    .line 2
    invoke-static {v1}, Lkk0;->c(I)V

    const-string v1, "BaseNativeActivity surfaceChanged"

    .line 3
    invoke-static {v1}, Lcom/autonavi/amapauto/Debug/AutoSysTrace;->BeginSection(Ljava/lang/String;)V

    .line 4
    invoke-static {}, Lcom/autonavi/amapauto/framework/AutoLoader;->i()Lcom/autonavi/amapauto/framework/AutoLoader;

    move-result-object v2

    const-string v3, "Activity surfaceChanged init"

    invoke-virtual {v2, v3, v0}, Lcom/autonavi/amapauto/framework/AutoLoader;->a(Ljava/lang/String;Z)V

    .line 5
    invoke-static {}, Lcom/autonavi/amapauto/framework/AutoLoader;->i()Lcom/autonavi/amapauto/framework/AutoLoader;

    move-result-object v2

    const-wide/16 v3, 0x3

    invoke-virtual {v2, v3, v4}, Lcom/autonavi/amapauto/framework/AutoLoader;->b(J)V

    .line 6
    invoke-static {}, Lup;->h()Lup;

    move-result-object v2

    invoke-interface {p1}, Landroid/view/SurfaceHolder;->getSurface()Landroid/view/Surface;

    move-result-object p1

    invoke-virtual {v2, p1, p2, p3, p4}, Lup;->a(Landroid/view/Surface;III)V

    .line 7
    invoke-static {}, Lcom/autonavi/amapauto/framework/AutoLoader;->i()Lcom/autonavi/amapauto/framework/AutoLoader;

    move-result-object p1

    const-string p2, "Activity surfaceChanged End"

    invoke-virtual {p1, p2, v0}, Lcom/autonavi/amapauto/framework/AutoLoader;->a(Ljava/lang/String;Z)V

    .line 8
    invoke-static {v1}, Lcom/autonavi/amapauto/Debug/AutoSysTrace;->EndSection(Ljava/lang/String;)V

    .line 9
    iget-boolean p1, p0, Lpd;->p:Z

    if-eqz p1, :cond_40

    .line 10
    invoke-static {}, Lup;->h()Lup;

    move-result-object p1

    invoke-virtual {p1}, Lup;->d()V

    :cond_40
    return-void
.end method

.method public surfaceCreated(Landroid/view/SurfaceHolder;)V
    .registers 7

    const-string v0, "BaseNativeActivity surfaceCreated begin"

    .line 1
    invoke-static {v0}, Lcom/autonavi/amapauto/Hook;->a(Ljava/lang/String;)V

    .line 2
    invoke-virtual {p0}, Landroid/app/Activity;->isFinishing()Z

    move-result v0

    if-nez v0, :cond_f

    iget-boolean v0, p0, Lpd;->o:Z

    if-eqz v0, :cond_22

    .line 3
    :cond_f
    invoke-static {}, Lxd;->z()Lxd;

    move-result-object v0

    invoke-virtual {v0}, Lxd;->n()Ljava/lang/String;

    move-result-object v0

    invoke-static {v0}, Lsd;->b(Ljava/lang/String;)Z

    move-result v0

    if-eqz v0, :cond_22

    const/16 v0, 0x77

    .line 4
    invoke-static {v0}, Ljava/lang/System;->exit(I)V

    .line 5
    :cond_22
    invoke-static {}, Lcom/autonavi/amapauto/framework/AutoLoader;->i()Lcom/autonavi/amapauto/framework/AutoLoader;

    move-result-object v0

    iget v0, v0, Lcom/autonavi/amapauto/framework/AutoLoader;->h:I

    const/4 v1, 0x3

    if-eqz v0, :cond_33

    invoke-static {}, Lcom/autonavi/amapauto/framework/AutoLoader;->i()Lcom/autonavi/amapauto/framework/AutoLoader;

    move-result-object v0

    iget v0, v0, Lcom/autonavi/amapauto/framework/AutoLoader;->h:I

    if-ne v0, v1, :cond_4a

    .line 6
    :cond_33
    invoke-static {}, Lcom/autonavi/amapauto/framework/AutoLoader;->i()Lcom/autonavi/amapauto/framework/AutoLoader;

    move-result-object v0

    invoke-static {}, Landroid/os/SystemClock;->uptimeMillis()J

    move-result-wide v2

    iput-wide v2, v0, Lcom/autonavi/amapauto/framework/AutoLoader;->e:J

    .line 7
    invoke-static {}, Lcom/autonavi/amapauto/framework/AutoLoader;->i()Lcom/autonavi/amapauto/framework/AutoLoader;

    move-result-object v0

    iput v1, v0, Lcom/autonavi/amapauto/framework/AutoLoader;->h:I

    .line 8
    invoke-static {}, Lcom/autonavi/amapauto/framework/AutoLoader;->i()Lcom/autonavi/amapauto/framework/AutoLoader;

    move-result-object v0

    invoke-virtual {v0}, Lcom/autonavi/amapauto/framework/AutoLoader;->b()V

    :cond_4a
    const/4 v0, 0x6

    .line 9
    invoke-static {v0}, Lkk0;->c(I)V

    .line 10
    sget-object v1, Lcom/autonavi/amapauto/MapApplication;->n:Lcom/autonavi/amapauto/MapApplication;

    invoke-virtual {v1, v0}, Lcom/autonavi/amapauto/MapApplication;->a(I)V

    const-string v0, "BaseNativeActivity surfaceCreated"

    .line 11
    invoke-static {v0}, Lcom/autonavi/amapauto/Debug/AutoSysTrace;->BeginSection(Ljava/lang/String;)V

    .line 12
    invoke-static {}, Lcom/autonavi/amapauto/framework/AutoLoader;->i()Lcom/autonavi/amapauto/framework/AutoLoader;

    move-result-object v1

    const/4 v2, 0x1

    const-string v3, "Activity surfaceCreated init"

    invoke-virtual {v1, v3, v2}, Lcom/autonavi/amapauto/framework/AutoLoader;->a(Ljava/lang/String;Z)V

    .line 13
    invoke-static {}, Lcom/autonavi/amapauto/framework/AutoLoader;->i()Lcom/autonavi/amapauto/framework/AutoLoader;

    move-result-object v1

    const-wide/16 v3, 0x1

    invoke-virtual {v1, v3, v4}, Lcom/autonavi/amapauto/framework/AutoLoader;->b(J)V

    .line 14
    invoke-static {}, Lup;->h()Lup;

    move-result-object v1

    invoke-interface {p1}, Landroid/view/SurfaceHolder;->getSurface()Landroid/view/Surface;

    move-result-object p1

    invoke-virtual {v1, p1}, Lup;->a(Landroid/view/Surface;)V

    .line 15
    invoke-static {}, Lcom/autonavi/amapauto/framework/AutoLoader;->i()Lcom/autonavi/amapauto/framework/AutoLoader;

    move-result-object p1

    const-string v1, "Activity surfaceCreated End"

    invoke-virtual {p1, v1, v2}, Lcom/autonavi/amapauto/framework/AutoLoader;->a(Ljava/lang/String;Z)V

    .line 16
    invoke-static {v0}, Lcom/autonavi/amapauto/Debug/AutoSysTrace;->EndSection(Ljava/lang/String;)V

    const-string p1, "BaseNativeActivity surfaceCreated end"

    .line 17
    invoke-static {p1}, Lcom/autonavi/amapauto/Hook;->a(Ljava/lang/String;)V

    return-void
.end method

.method public surfaceDestroyed(Landroid/view/SurfaceHolder;)V
    .registers 7

    const/4 p1, 0x0

    .line 1
    iput-boolean p1, p0, Lpd;->q:Z

    const/16 v0, 0x8

    .line 2
    invoke-static {v0}, Lkk0;->c(I)V

    .line 3
    sget-object v1, Lcom/autonavi/amapauto/MapApplication;->n:Lcom/autonavi/amapauto/MapApplication;

    invoke-virtual {v1, v0}, Lcom/autonavi/amapauto/MapApplication;->a(I)V

    const-string v0, "BaseNativeActivity surfaceDestroyed"

    .line 4
    invoke-static {v0}, Lcom/autonavi/amapauto/Debug/AutoSysTrace;->BeginSection(Ljava/lang/String;)V

    .line 5
    invoke-static {}, Lcom/autonavi/amapauto/framework/AutoLoader;->i()Lcom/autonavi/amapauto/framework/AutoLoader;

    move-result-object v1

    const/4 v2, 0x1

    const-string v3, "Activity surfaceDestroyed init"

    invoke-virtual {v1, v3, v2}, Lcom/autonavi/amapauto/framework/AutoLoader;->a(Ljava/lang/String;Z)V

    .line 6
    invoke-static {}, Lcom/autonavi/amapauto/framework/AutoLoader;->i()Lcom/autonavi/amapauto/framework/AutoLoader;

    move-result-object v1

    const-wide/16 v3, 0x2

    invoke-virtual {v1, v3, v4}, Lcom/autonavi/amapauto/framework/AutoLoader;->b(J)V

    .line 7
    invoke-static {}, Lup;->h()Lup;

    move-result-object v1

    invoke-virtual {p0}, Landroid/app/Activity;->isFinishing()Z

    move-result v3

    invoke-virtual {v1, v3}, Lup;->d(Z)V

    .line 8
    invoke-static {}, Lcom/autonavi/amapauto/framework/AutoLoader;->i()Lcom/autonavi/amapauto/framework/AutoLoader;

    move-result-object v1

    iput p1, v1, Lcom/autonavi/amapauto/framework/AutoLoader;->h:I

    .line 9
    invoke-static {}, Lcom/autonavi/amapauto/framework/AutoLoader;->i()Lcom/autonavi/amapauto/framework/AutoLoader;

    move-result-object p1

    const-string v1, "Activity surfaceDestroyed End"

    invoke-virtual {p1, v1, v2}, Lcom/autonavi/amapauto/framework/AutoLoader;->a(Ljava/lang/String;Z)V

    .line 10
    invoke-static {v0}, Lcom/autonavi/amapauto/Debug/AutoSysTrace;->EndSection(Ljava/lang/String;)V

    return-void
.end method

.method public surfaceRedrawNeeded(Landroid/view/SurfaceHolder;)V
    .registers 2

    return-void
.end method
