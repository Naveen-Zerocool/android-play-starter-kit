package {{PACKAGE}}.core.data.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import {{PACKAGE}}.core.data.repository.ItemRepository
import {{PACKAGE}}.core.data.repository.OfflineFirstItemRepository

@Module
@InstallIn(SingletonComponent::class)
internal interface DataModule {
    @Binds
    fun bindsItemRepository(repository: OfflineFirstItemRepository): ItemRepository
}
