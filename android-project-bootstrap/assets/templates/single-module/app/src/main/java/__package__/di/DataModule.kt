package {{PACKAGE}}.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import {{PACKAGE}}.data.repository.ItemRepository
import {{PACKAGE}}.data.repository.OfflineFirstItemRepository

@Module
@InstallIn(SingletonComponent::class)
interface DataModule {
    @Binds
    fun bindsItemRepository(repository: OfflineFirstItemRepository): ItemRepository
}
