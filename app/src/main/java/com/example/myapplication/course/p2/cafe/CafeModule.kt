package com.example.myapplication.course.p2.cafe

import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import java.time.Clock
import javax.inject.Singleton

// region module
@Module
@InstallIn(SingletonComponent::class)
abstract class CafeModule {

    // @Binds: "ai xin OrderRepository thì đưa InMemoryOrderRepository".
    @Binds
    @Singleton
    abstract fun bindOrderRepository(impl: InMemoryOrderRepository): OrderRepository

    @Binds
    @PoliteStyle
    abstract fun bindPoliteGreeter(impl: PoliteGreeter): Greeter

    @Binds
    @CasualStyle
    abstract fun bindCasualGreeter(impl: CasualGreeter): Greeter

    companion object {
        // @Provides: Clock là class của Java, ta không thể thêm @Inject vào constructor của nó.
        @Provides
        @Lesson0207Clock
        fun provideClock(): Clock = Clock.systemDefaultZone()
    }
}
// endregion
